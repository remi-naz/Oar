package dev.ridill.oar.moneyPiles.presentation.allPiles

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.fund_added_to_pile
import dev.ridill.oar.shared.resources.fund_withdrawn_from_pile
import dev.ridill.oar.shared.resources.pile_deleted
import dev.ridill.oar.shared.resources.pile_saved
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.ui.navigation.AddEditMoneyPileResult
import dev.ridill.oar.core.ui.navigation.PileFundMovementResult
import dev.ridill.oar.moneyPiles.domain.repository.AllPilesRepository
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class AllPilesViewModel internal constructor(
    private val savedStateHandle: SavedStateHandle,
    repo: AllPilesRepository,
    private val eventBus: EventBus<AllPilesEvent>,
) : ViewModel() {

    val includeCompletedPiles = savedStateHandle
        .getStateFlow(SHOW_COMPLETED, false)

    val pilesPagingData = includeCompletedPiles
        .flatMapLatest { includeLocked ->
            repo.getAllPilesPagedGroupedByCompleted(includeCompleted = includeLocked)
        }
        .cachedIn(viewModelScope)

    val events = eventBus.eventFlow

    fun onIncludeLockedPilesToggle(includeLocked: Boolean) {
        savedStateHandle[SHOW_COMPLETED] = includeLocked
    }

    fun onAddEditPileResult(result: AddEditMoneyPileResult) = viewModelScope.launch {
        val message = when (result) {
            AddEditMoneyPileResult.PILE_DELETED -> UiText.StringResource(Res.string.pile_deleted)
            AddEditMoneyPileResult.PILE_SAVED -> UiText.StringResource(Res.string.pile_saved)
        }

        eventBus.send(AllPilesEvent.ShowUiMessage(message))
    }

    fun onPileFundMovementResult(result: PileFundMovementResult) = viewModelScope.launch {
        eventBus.send(
            AllPilesEvent.ShowUiMessage(
                UiText.StringResource(
                    when (result) {
                        PileFundMovementResult.FUND_ADDED -> Res.string.fund_added_to_pile
                        PileFundMovementResult.FUND_WITHDRAWN -> Res.string.fund_withdrawn_from_pile
                    }
                )
            )
        )
    }

    sealed interface AllPilesEvent {
        data class ShowUiMessage(val text: UiText) : AllPilesEvent
    }
}

private const val SHOW_COMPLETED = "SHOW_COMPLETED"
