package dev.ridill.oar.schedules.presentation.addEditSchedule

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.serialization.saved
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.savedstate.serialization.serializers.MutableStateFlowSerializer
import dev.ridill.oar.core.domain.util.combineTuple
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_invalid_amount
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.ExpEvalService
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.domain.util.Zero
import dev.ridill.oar.core.domain.util.asStateFlow
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.core.domain.util.plus
import dev.ridill.oar.core.ui.util.textAsFlow
import dev.ridill.oar.core.domain.util.withHourAndMinute
import dev.ridill.oar.core.ui.navigation.AddEditScheduleResult
import dev.ridill.oar.core.ui.navigation.AddEditScheduleRoute
import dev.ridill.oar.core.ui.navigation.INVALID_ID_LONG
import dev.ridill.oar.core.ui.navigation.toSchedule
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.model.ScheduleRepetition
import dev.ridill.oar.schedules.domain.repository.AddEditScheduleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.serialization.builtins.nullable

class AddEditScheduleViewModel internal constructor(
    val route: AddEditScheduleRoute,
    private val savedStateHandle: SavedStateHandle,
    private val cycleRepo: BudgetCycleRepository,
    private val repo: AddEditScheduleRepository,
    private val evalService: ExpEvalService,
    private val eventBus: EventBus<AddEditScheduleEvent>,
    private val currencyInfo: CurrencyInfoProvider,
    private val numberFormatter: NumberFormatter
) : ViewModel(), AddEditScheduleActions {

    private val isLoading = MutableStateFlow(false)

    private val coercedIdArg: Long
        get() = route.scheduleId.coerceAtLeast(EntityIds.DEFAULT_ID_LONG)

    private val scheduleInput: MutableStateFlow<Schedule?> by savedStateHandle.saved(
        serializer = MutableStateFlowSerializer(Schedule.serializer().nullable),
        key = SCHEDULE_INPUT
    ) { MutableStateFlow(null) }
    private val currency = scheduleInput
        .mapLatest { it?.currency ?: currencyInfo.deviceCurrency }
        .distinctUntilChanged()

    val amountInputState = savedStateHandle.saveable(
        key = "AMOUNT_INPUT_STATE",
        saver = TextFieldState.Saver,
        init = { TextFieldState() }
    )

    private val isAmountInputAnExpression = amountInputState.textAsFlow()
        .mapLatest { evalService.isExpression(it) }
        .distinctUntilChanged()

    val noteInputState = savedStateHandle.saveable(
        key = "NOTE_INPUT_STATE",
        saver = TextFieldState.Saver,
        init = { TextFieldState() }
    )

    private val selectedTagId = scheduleInput
        .mapLatest { it?.tagId }
        .distinctUntilChanged()

    private val timestamp = scheduleInput
        .mapLatest { it?.nextPaymentTimestamp ?: DateUtil.now().plus(1, DateTimeUnit.DAY) }
        .distinctUntilChanged()

    private val scheduleFolderId = scheduleInput
        .mapLatest { it?.folderId }
        .distinctUntilChanged()

    private val fundMovement = scheduleInput
        .mapLatest { it?.type ?: FundMovement.OUT }
        .distinctUntilChanged()

    private val selectedRepetition = scheduleInput
        .mapLatest { it?.repetition ?: ScheduleRepetition.NO_REPEAT }
        .distinctUntilChanged()

    private val showDeleteConfirmation = savedStateHandle
        .getStateFlow(SHOW_DELETE_CONFIRMATION, false)

    private val amountRecommendations = repo.getAmountRecommendations()

    private val showDatePicker = savedStateHandle.getStateFlow(SHOW_DATE_PICKER, false)
    private val showTimePicker = savedStateHandle.getStateFlow(SHOW_TIME_PICKER, false)

    private val linkedFolderName = scheduleFolderId.flatMapLatest { selectedId ->
        repo.getFolderNameForId(selectedId)
    }.distinctUntilChanged()

    private val menuOptions = MutableStateFlow<Set<AddEditScheduleOption>>(emptySet())

    val state = combineTuple(
        isLoading,
        currency,
        fundMovement,
        isAmountInputAnExpression,
        amountRecommendations,
        timestamp,
        showDatePicker,
        showTimePicker,
        selectedTagId,
        showDeleteConfirmation,
        linkedFolderName,
        selectedRepetition,
        menuOptions,
    ).mapLatest { (
                      isLoading,
                      currency,
                      transactionType,
                      isAmountInputAnExpression,
                      amountRecommendations,
                      timestamp,
                      showDatePicker,
                      showTimePicker,
                      selectedTagId,
                      showDeleteConfirmation,
                      linkedFolderName,
                      selectedRepetition,
                      menuOptions,
                  ) ->
        AddEditScheduleState(
            menuOptions = menuOptions,
            currency = currency,
            isLoading = isLoading,
            fundMovement = transactionType,
            isAmountInputAnExpression = isAmountInputAnExpression,
            amountRecommendations = amountRecommendations,
            timestamp = timestamp,
            showDatePicker = showDatePicker,
            showTimePicker = showTimePicker,
            selectedTagId = selectedTagId,
            showDeleteConfirmation = showDeleteConfirmation,
            linkedFolderName = linkedFolderName,
            selectedRepetition = selectedRepetition,
        )
    }
        .onStart { buildMenuOptions() }
        .asStateFlow(viewModelScope, AddEditScheduleState(currency = currencyInfo.deviceCurrency))

    val events = eventBus.eventFlow

    init {
        onInit()
    }

    private fun onInit() {
        if (scheduleInput.value != null) return

        viewModelScope.launch {
            val activeCycle = cycleRepo.getActiveCycle()
            val loadedSchedule: Schedule? = when {
                // ID not invalid means we're editing an existing schedule
                route.scheduleId != INVALID_ID_LONG -> repo.getScheduleById(route.scheduleId)

                // Creating a new with/without prior inputs from a transaction
                else -> route.inputs?.toSchedule()
            }

            val isFreshSchedule = loadedSchedule == null
            val schedule = loadedSchedule ?: Schedule.new(currencyInfo.deviceCurrency).copy(
                currencyCode = (activeCycle?.currency ?: currencyInfo.deviceCurrency).currencyCode
            )

            val dateNow = DateUtil.now()
            val nextPaymentTimestamp = schedule.nextPaymentTimestamp
                ?.takeIf { (it > dateNow) }
                ?: dateNow.plus(1, DateTimeUnit.DAY)

            scheduleInput.update {
                schedule.copy(
                    nextPaymentTimestamp = nextPaymentTimestamp
                )
            }
            amountInputState.setTextAndPlaceCursorAtEnd(
                if (isFreshSchedule) "" else numberFormatter.number(
                    schedule.amount,
                    isGroupingUsed = false
                )
            )
            noteInputState.setTextAndPlaceCursorAtEnd(schedule.note.orEmpty())
        }
    }

    private fun buildMenuOptions() {
        menuOptions.update {
            when {
                // New schedule has no actions
                route.scheduleId == INVALID_ID_LONG -> emptySet()
                // Existing schedule has all actions
                else -> AddEditScheduleOption.entries.toSet()
            }
        }
    }

    override fun onCurrencySelect(currency: Currency) {
        scheduleInput.update { it?.copy(currencyCode = currency.currencyCode) }
    }

    override fun refreshCurrentDateTime() {
        repo.refreshCurrentDateTime()
    }

    override fun onAmountFocusLost() {
        evaluateAmountInput()
    }

    override fun onEvaluateExpressionClick() {
        evaluateAmountInput()
    }

    private fun evaluateAmountInput() {
        val amountInput = amountInputState.text
            .trim()
            .ifEmpty { return }
            .toString()

        val isExpression = evalService.isExpression(amountInput)
        val result = if (isExpression) evalService.evalOrNull(amountInput)
        else numberFormatter.parseNumber(amountInput)
        amountInputState.setTextAndPlaceCursorAtEnd(numberFormatter.number(result.orZero()))
    }

    override fun onRecommendedAmountClick(amount: Long) {
        scheduleInput.update {
            it?.copy(
                amount = amount.toDouble()
            )
        }
    }

    override fun onTagSelect(tagId: Long?) {
        scheduleInput.update { current ->
            current?.copy(
                tagId = tagId?.takeIf { it != current?.tagId }
            )
        }
    }

    override fun onTimestampClick() {
        savedStateHandle[SHOW_DATE_PICKER] = true
    }

    override fun onDateSelectionDismiss() {
        savedStateHandle[SHOW_DATE_PICKER] = false
    }

    override fun onDateSelectionConfirm(millis: Long) {
        scheduleInput.update {
            it?.copy(
                nextPaymentTimestamp = DateUtil.dateFromMillisWithTime(
                    millis = millis,
                    time = it?.nextPaymentTimestamp?.time
                        ?: DateUtil.timeNow(),
                    timeZone = TimeZone.UTC
                )
            )
        }
        savedStateHandle[SHOW_DATE_PICKER] = false
    }

    override fun onPickTimeClick() {
        savedStateHandle[SHOW_DATE_PICKER] = false
        savedStateHandle[SHOW_TIME_PICKER] = true
    }

    override fun onTimeSelectionDismiss() {
        savedStateHandle[SHOW_TIME_PICKER] = false
    }

    override fun onTimeSelectionConfirm(hour: Int, minute: Int) {
        scheduleInput.update {
            it?.copy(
                nextPaymentTimestamp = it?.nextPaymentTimestamp
                    ?.withHourAndMinute(hour, minute)
                    ?: DateUtil.now().plus(1, DateTimeUnit.DAY)
            )
        }
        savedStateHandle[SHOW_TIME_PICKER] = false
    }

    override fun onPickDateClick() {
        savedStateHandle[SHOW_TIME_PICKER] = false
        savedStateHandle[SHOW_DATE_PICKER] = true
    }

    override fun onTypeChange(type: FundMovement) {
        scheduleInput.update {
            it?.copy(
                type = type
            )
        }
    }

    override fun onOptionClick(option: AddEditScheduleOption) {
        when (option) {
            AddEditScheduleOption.DELETE -> {
                savedStateHandle[SHOW_DELETE_CONFIRMATION] = true
            }
        }
    }

    override fun onDeleteDismiss() {
        savedStateHandle[SHOW_DELETE_CONFIRMATION] = false
    }

    override fun onDeleteConfirm() {
        viewModelScope.launch {
            isLoading.update { true }
            repo.deleteSchedule(coercedIdArg)
            isLoading.update { false }
            savedStateHandle[SHOW_DELETE_CONFIRMATION] = false
            eventBus.send(AddEditScheduleEvent.NavigateUpWithResult(AddEditScheduleResult.SCHEDULE_DELETED))
        }
    }

    override fun onSelectFolderClick() {
        viewModelScope.launch {
            eventBus.send(AddEditScheduleEvent.LaunchFolderSelection(scheduleInput.value?.folderId))
        }
    }

    fun onFolderSelectionResult(id: Long) {
        scheduleInput.update { current ->
            current?.copy(
                folderId = id.takeIf { it != INVALID_ID_LONG }
            )
        }
    }

    override fun onRepetitionSelect(repetition: ScheduleRepetition) {
        scheduleInput.update { it?.copy(repetition = repetition) }
    }

    override fun onSaveClick() {
        viewModelScope.launch {
            val noteInput = noteInputState.text.trim().toString()
            val input = scheduleInput.value?.copy(
                note = noteInput.ifEmpty { null }
            ) ?: return@launch

            val amountInput = amountInputState.text.trim().toString()
            if (amountInput.isEmpty()) {
                eventBus.send(
                    AddEditScheduleEvent.ShowUiMessage(
                        UiText.StringResource(Res.string.error_invalid_amount, true)
                    )
                )
                return@launch
            }

            val isExp = evalService.isExpression(amountInput)
            val evaluatedAmount = (if (isExp) evalService.evalOrNull(amountInput)
            else numberFormatter.parseNumber(amountInput)) ?: -1.0
            if (evaluatedAmount < Double.Zero) {
                eventBus.send(
                    AddEditScheduleEvent.ShowUiMessage(
                        UiText.StringResource(
                            Res.string.error_invalid_amount,
                            true
                        )
                    )
                )
                return@launch
            }

            isLoading.update { true }
            repo.saveSchedule(input.copy(amount = evaluatedAmount))
            isLoading.update { false }
            eventBus.send(AddEditScheduleEvent.NavigateUpWithResult(AddEditScheduleResult.SCHEDULE_SAVED))
        }
    }

    sealed interface AddEditScheduleEvent {
        data class ShowUiMessage(val uiText: UiText) : AddEditScheduleEvent
        data class NavigateUpWithResult(val result: AddEditScheduleResult) : AddEditScheduleEvent
        data class LaunchFolderSelection(val preselectedId: Long?) : AddEditScheduleEvent
    }
}

private const val SCHEDULE_INPUT = "SCHEDULE_INPUT"
private const val SHOW_DELETE_CONFIRMATION = "SHOW_DELETE_CONFIRMATION"
private const val SHOW_DATE_PICKER = "SHOW_DATE_PICKER"
private const val SHOW_TIME_PICKER = "SHOW_TIME_PICKER"
