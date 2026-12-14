package dev.ridill.oar.transactions.presentation.addEditTransaction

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
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.ExpEvalService
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.domain.util.Zero
import dev.ridill.oar.core.domain.util.asStateFlow
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.core.ui.util.textAsFlow
import dev.ridill.oar.core.domain.util.withHourAndMinute
import dev.ridill.oar.core.ui.navigation.AddEditTransactionRoute
import dev.ridill.oar.core.ui.navigation.AddEditTxResult
import dev.ridill.oar.core.ui.navigation.INVALID_ID_LONG
import dev.ridill.oar.core.ui.navigation.ScheduleInputs
import dev.ridill.oar.core.ui.navigation.toScheduleInputs
import dev.ridill.oar.transactions.domain.model.Transaction
import dev.ridill.oar.transactions.domain.repository.AddEditTransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.serialization.builtins.nullable

class AddEditTransactionViewModel(
    val route: AddEditTransactionRoute,
    private val savedStateHandle: SavedStateHandle,
    private val cycleRepo: BudgetCycleRepository,
    private val transactionRepo: AddEditTransactionRepository,
    private val evalService: ExpEvalService,
    private val eventBus: EventBus<AddEditTransactionEvent>,
    private val currencyInfo: CurrencyInfoProvider,
    private val numberFormatter: NumberFormatter,
    private val dateFormatter: DateFormatter
) : ViewModel(), AddEditTransactionActions {

    private val isLoading = MutableStateFlow(false)

    private val coercedIdArg: Long
        get() = route.transactionId.coerceAtLeast(EntityIds.DEFAULT_ID_LONG)

    private val txInput: MutableStateFlow<Transaction?> by savedStateHandle.saved(
        serializer = MutableStateFlowSerializer(Transaction.serializer().nullable),
        key = TX_INPUT
    ) { MutableStateFlow(null) }
    private val currency = txInput.mapLatest { it?.currency ?: currencyInfo.deviceCurrency }
        .distinctUntilChanged()

    val amountInputState = savedStateHandle.saveable(
        key = "AMOUNT_INPUT_STATE",
        saver = TextFieldState.Saver,
        init = { TextFieldState() }
    )

    private val selectedCycleId = txInput.mapLatest { it?.cycleId }
        .distinctUntilChanged()
    private val cycleDescription = selectedCycleId
        .flatMapLatest { id ->
            id?.let(cycleRepo::getCycleByIdFlow)
                ?: flowOf(null)
        }
        .mapLatest { cycle -> cycle?.let { dateFormatter.dateRange(it.startDate, it.endDate) } }
        .distinctUntilChanged()

    private val isAmountInputAnExpression = amountInputState.textAsFlow()
        .mapLatest { evalService.isExpression(it) }
        .distinctUntilChanged()

    val noteInputState = savedStateHandle.saveable(
        key = "NOTE_INPUT_STATE",
        saver = TextFieldState.Saver,
        init = { TextFieldState() }
    )

    private val selectedTagId = txInput.mapLatest { it?.tagId }
        .distinctUntilChanged()

    private val timestamp = txInput.mapLatest { it?.timestamp ?: DateUtil.now() }
        .distinctUntilChanged()

    private val transactionFolderId = txInput.mapLatest { it?.folderId }
        .distinctUntilChanged()

    private val fundMovement = txInput.mapLatest { it?.type ?: FundMovement.OUT }
        .distinctUntilChanged()

    private val isTransactionExcluded = txInput.mapLatest { it?.excluded == true }
        .distinctUntilChanged()

    private val showDeleteConfirmation = savedStateHandle
        .getStateFlow(SHOW_DELETE_CONFIRMATION, false)

    private val amountRecommendations = transactionRepo.getAmountRecommendations()

    private val showDatePicker = savedStateHandle.getStateFlow(SHOW_DATE_PICKER, false)
    private val showTimePicker = savedStateHandle.getStateFlow(SHOW_TIME_PICKER, false)

    private val linkedFolderName = transactionFolderId.flatMapLatest { selectedId ->
        transactionRepo.getFolderNameForId(selectedId)
    }.distinctUntilChanged()

    private val menuOptions = MutableStateFlow<Set<AddEditTxOption>>(emptySet())

    val state = combineTuple(
        isLoading,
        currency,
        fundMovement,
        isAmountInputAnExpression,
        amountRecommendations,
        timestamp,
        showDatePicker,
        showTimePicker,
        isTransactionExcluded,
        selectedTagId,
        showDeleteConfirmation,
        linkedFolderName,
        cycleDescription,
        selectedCycleId,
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
                      isTransactionExcluded,
                      selectedTagId,
                      showDeleteConfirmation,
                      linkedFolderName,
                      cycleDescription,
                      selectedCycleId,
                      menuOptions,
                  ) ->
        AddEditTransactionState(
            isLoading = isLoading,
            currency = currency,
            fundMovement = transactionType,
            isAmountInputAnExpression = isAmountInputAnExpression,
            amountRecommendations = amountRecommendations,
            timestamp = timestamp,
            showDatePicker = showDatePicker,
            showTimePicker = showTimePicker,
            isTransactionExcluded = isTransactionExcluded,
            selectedTagId = selectedTagId,
            showDeleteConfirmation = showDeleteConfirmation,
            linkedFolderName = linkedFolderName,
            cycleDescription = cycleDescription,
            selectedCycleId = selectedCycleId,
            menuOptions = menuOptions,
        )
    }
        .onStart { buildMenuOptions() }
        .asStateFlow(viewModelScope, AddEditTransactionState(currency = currencyInfo.deviceCurrency))

    val events = eventBus.eventFlow

    init {
        onInit()
    }

    private fun onInit() {
        if (txInput.value != null) return

        viewModelScope.launch {
            val activeCycle = cycleRepo.getActiveCycle()
            var transaction = transactionRepo
                .getTransactionById(route.transactionId) ?: (txInput.value
                ?: Transaction.new(currencyInfo.deviceCurrency)).copy(
                cycleId = activeCycle?.id ?: EntityIds.INVALID_ID_LONG,
                currencyCode = (activeCycle?.currency ?: currencyInfo.deviceCurrency).currencyCode,
            )
            if (route.isDuplicateMode) {
                transaction = transaction.copy(id = EntityIds.DEFAULT_ID_LONG)
            }

            txInput.update {
                transaction.copy(
                    folderId = route.linkFolderId ?: transaction.folderId,
                )
            }
            amountInputState.setTextAndPlaceCursorAtEnd(transaction.amount)
            noteInputState.setTextAndPlaceCursorAtEnd(transaction.note)
        }
    }

    private fun buildMenuOptions() {
        menuOptions.update {
            when {
                // New transaction has only schedule option
                route.transactionId == INVALID_ID_LONG -> setOf(AddEditTxOption.CREATE_SCHEDULE_FROM_TRANSACTION)
                // Duplicated transaction does not have any actions
                route.isDuplicateMode -> emptySet()
                // Existing transaction has all actions
                else -> AddEditTxOption.entries.toSet()
            }
        }
    }

    override fun onCurrencySelect(currency: Currency) {
        txInput.update { it?.copy(currencyCode = currency.currencyCode) }
    }

    fun onCycleSelect(id: Long?) {
        if (id == null) return
        txInput.update { it?.copy(cycleId = id) }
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
        amountInputState.setTextAndPlaceCursorAtEnd(
            numberFormatter.number(
                value = amount,
                isGroupingUsed = false
            )
        )
    }

    override fun onTagSelect(tagId: Long?) {
        txInput.update { current ->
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
        txInput.update {
            it?.copy(
                timestamp = DateUtil.dateFromMillisWithTime(
                    millis = millis,
                    time = it?.timestamp?.time ?: DateUtil.timeNow(),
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
        txInput.update {
            it?.copy(
                timestamp = it?.timestamp
                    ?.withHourAndMinute(hour, minute)
                    ?: DateUtil.now()
            )
        }
        savedStateHandle[SHOW_TIME_PICKER] = false
    }

    override fun onPickDateClick() {
        savedStateHandle[SHOW_TIME_PICKER] = false
        savedStateHandle[SHOW_DATE_PICKER] = true
    }

    override fun onTypeChange(type: FundMovement) {
        txInput.update {
            it?.copy(
                type = type
            )
        }
    }

    override fun onExclusionToggle(excluded: Boolean) {
        txInput.update {
            it?.copy(
                excluded = excluded
            )
        }
    }

    override fun onOptionClick(option: AddEditTxOption) {
        when (option) {
            AddEditTxOption.DELETE -> {
                savedStateHandle[SHOW_DELETE_CONFIRMATION] = true
            }

            AddEditTxOption.CREATE_SCHEDULE_FROM_TRANSACTION -> {
                onConvertToScheduleOptionClick()
            }

            AddEditTxOption.DUPLICATE -> {
                onDuplicateOptionClick()
            }
        }
    }

    private fun onConvertToScheduleOptionClick() = viewModelScope.launch {
        eventBus.send(
            AddEditTransactionEvent
                .NavigateToScheduleConversion(txInput.value?.toScheduleInputs())
        )
    }

    private fun onDuplicateOptionClick() = viewModelScope.launch {
        txInput.value?.id?.let {
            eventBus.send(
                AddEditTransactionEvent
                    .NavigateToDuplicateTransactionCreation(it)
            )
        }
    }

    override fun onDeleteDismiss() {
        savedStateHandle[SHOW_DELETE_CONFIRMATION] = false
    }

    override fun onDeleteConfirm() {
        viewModelScope.launch {
            isLoading.update { true }
            transactionRepo.deleteTransaction(coercedIdArg)
            isLoading.update { false }
            savedStateHandle[SHOW_DELETE_CONFIRMATION] = false
            eventBus.send(AddEditTransactionEvent.NavigateUpWithResult(AddEditTxResult.TRANSACTION_DELETED))
        }
    }

    override fun onSelectFolderClick() {
        viewModelScope.launch {
            eventBus.send(AddEditTransactionEvent.LaunchFolderSelection(txInput.value?.folderId))
        }
    }

    fun onFolderSelectionResult(id: Long) {
        txInput.update { current ->
            current?.copy(
                folderId = id.takeIf { it != INVALID_ID_LONG }
            )
        }
    }

    override fun onSaveClick() {
        viewModelScope.launch {
            val noteInput = noteInputState.text.trim().toString()
            val txInput = txInput.value?.copy(
                note = noteInput
            ) ?: return@launch
            val amountInput = amountInputState.text.trim().toString()
            if (amountInput.isEmpty()) {
                eventBus.send(
                    AddEditTransactionEvent.ShowUiMessage(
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
                    AddEditTransactionEvent.ShowUiMessage(
                        UiText.StringResource(
                            Res.string.error_invalid_amount,
                            true
                        )
                    )
                )
                return@launch
            }
            isLoading.update { true }
            transactionRepo.saveTransaction(
                transaction = txInput.copy(
                    amount = evaluatedAmount.toString(),
                )
            )
            isLoading.update { false }
            eventBus.send(AddEditTransactionEvent.NavigateUpWithResult(AddEditTxResult.TRANSACTION_SAVED))
        }
    }

    sealed interface AddEditTransactionEvent {
        data class ShowUiMessage(val uiText: UiText) : AddEditTransactionEvent
        data class NavigateUpWithResult(val result: AddEditTxResult) :
            AddEditTransactionEvent

        data class LaunchFolderSelection(val preselectedId: Long?) : AddEditTransactionEvent
        data class NavigateToDuplicateTransactionCreation(val id: Long) :
            AddEditTransactionEvent

        data class NavigateToScheduleConversion(
            val inputs: ScheduleInputs?,
        ) : AddEditTransactionEvent
    }
}

private const val TX_INPUT = "TX_INPUT"
private const val SHOW_DELETE_CONFIRMATION = "SHOW_DELETE_CONFIRMATION"
private const val SHOW_DATE_PICKER = "SHOW_DATE_PICKER"
private const val SHOW_TIME_PICKER = "SHOW_TIME_PICKER"
