package dev.ridill.oar.budgetCycles.presentation.budgetUpdate

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.serialization.saved
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.savedstate.serialization.serializers.MutableStateFlowSerializer
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_invalid_amount
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.core.ui.util.textAsFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.nullable

class UpdateBudgetViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val cycleRepo: BudgetCycleRepository,
    private val eventBus: EventBus<UpdateBudgetEvent>
) : ViewModel() {

    val currentBudget = cycleRepo.getActiveCycleFlow()
        .mapLatest { it?.budget.orZero() }
        .distinctUntilChanged()

    val budgetInputState = savedStateHandle.saveable(
        key = "BUDGET_INPUT_STATE",
        saver = TextFieldState.Saver,
        init = { TextFieldState() }
    )

    private val _budgetInputError: MutableStateFlow<UiText?> by savedStateHandle.saved(
        serializer = MutableStateFlowSerializer(UiText.serializer().nullable),
        key = BUDGET_INPUT_ERROR
    ) { MutableStateFlow(null) }
    val budgetInputError: StateFlow<UiText?> = _budgetInputError.asStateFlow()

    val events = eventBus.eventFlow

    init {
        collectBudgetInputState()
    }

    fun onConfirm() = viewModelScope.launch {
        val longValue = budgetInputState.text.toString().toLongOrNull() ?: -1L
        if (longValue <= -1L) {
            _budgetInputError.update {
                UiText.StringResource(
                    Res.string.error_invalid_amount,
                    true
                )
            }
            return@launch
        }
        cycleRepo.updateBudgetForActiveCycle(longValue)
        eventBus.send(UpdateBudgetEvent.BudgetUpdated)
    }

    private fun collectBudgetInputState() {
        budgetInputState.textAsFlow()
            .onEach {
                _budgetInputError.update { null }
            }.launchIn(viewModelScope)

    }

    sealed interface UpdateBudgetEvent {
        data object BudgetUpdated : UpdateBudgetEvent
    }
}

private const val BUDGET_INPUT_ERROR = "BUDGET_INPUT_ERROR"