package dev.ridill.oar.schedules.presentation.nav

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import androidx.navigation3.ui.NavDisplay
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.components.OnLifecycleStartEffect
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.components.slideInVerticallyWithFadeIn
import dev.ridill.oar.core.ui.components.slideOutVerticallyWithFadeOut
import dev.ridill.oar.core.ui.navigation.AddEditScheduleResult
import dev.ridill.oar.core.ui.navigation.AddEditScheduleRoute
import dev.ridill.oar.core.ui.navigation.FolderSelectedResult
import dev.ridill.oar.core.ui.navigation.FolderSelectionSheetRoute
import dev.ridill.oar.core.ui.navigation.INVALID_ID_LONG
import dev.ridill.oar.core.ui.navigation.LocalResultBus
import dev.ridill.oar.core.ui.navigation.NAV_ANIM_SCALE
import dev.ridill.oar.core.ui.navigation.OarNavigator
import dev.ridill.oar.core.ui.navigation.ResultEffect
import dev.ridill.oar.core.ui.util.getString
import dev.ridill.oar.schedules.presentation.addEditSchedule.AddEditScheduleScreen
import dev.ridill.oar.schedules.presentation.addEditSchedule.AddEditScheduleViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<NavKey>.scheduleEntries(
    navigator: OarNavigator,
    motionScheme: MotionScheme,
) {
    entry<AddEditScheduleRoute>(
        metadata = metadata {
            val slideAnimationSpec: FiniteAnimationSpec<IntOffset> = motionScheme.slowSpatialSpec()
            val fadeAnimationSpec: FiniteAnimationSpec<Float> = motionScheme.slowSpatialSpec()
            put(NavDisplay.TransitionKey) {
                slideInVerticallyWithFadeIn(
                    initialOffsetY = { it },
                    slideAnimationSpec = slideAnimationSpec,
                    fadeAnimationSpec = fadeAnimationSpec,
                ) togetherWith scaleOut(
                    animationSpec = fadeAnimationSpec,
                    targetScale = NAV_ANIM_SCALE,
                    transformOrigin = TransformOrigin.Center,
                ) + fadeOut(animationSpec = fadeAnimationSpec)
            }
            put(NavDisplay.PopTransitionKey) {
                scaleIn(
                    animationSpec = fadeAnimationSpec,
                    initialScale = NAV_ANIM_SCALE,
                    transformOrigin = TransformOrigin.Center,
                ) + fadeIn(animationSpec = fadeAnimationSpec) togetherWith slideOutVerticallyWithFadeOut(
                    targetOffsetY = { it },
                    slideAnimationSpec = slideAnimationSpec,
                    fadeAnimationSpec = fadeAnimationSpec,
                )
            }
            put(NavDisplay.PredictivePopTransitionKey) {
                scaleIn(
                    animationSpec = fadeAnimationSpec,
                    initialScale = NAV_ANIM_SCALE,
                    transformOrigin = TransformOrigin.Center,
                ) + fadeIn(animationSpec = fadeAnimationSpec) togetherWith slideOutVerticallyWithFadeOut(
                    targetOffsetY = { it },
                    slideAnimationSpec = slideAnimationSpec,
                    fadeAnimationSpec = fadeAnimationSpec,
                )
            }
        }
    ) { key ->
        val viewModel =
            koinViewModel<AddEditScheduleViewModel> { parametersOf(key) }

        OnLifecycleStartEffect(viewModel, block = viewModel::refreshCurrentDateTime)
        val amountInputState = viewModel.amountInputState
        val noteInputState = viewModel.noteInputState
        val state by viewModel.state.collectAsStateWithLifecycle()

        val isEditMode = key.scheduleId != INVALID_ID_LONG

        val snackbarController = rememberSnackbarController()

        val resultBus = LocalResultBus.current

        ResultEffect<FolderSelectedResult> { result ->
            viewModel.onFolderSelectionResult(result.id)
        }

        CollectFlowEffect(viewModel.events, snackbarController) { event ->
            when (event) {
                is AddEditScheduleViewModel.AddEditScheduleEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(
                        event.uiText.getString(),
                        event.uiText.isErrorText
                    )
                }

                is AddEditScheduleViewModel.AddEditScheduleEvent.LaunchFolderSelection -> {
                    navigator.navigate(
                        FolderSelectionSheetRoute(
                            preselectedId = event.preselectedId ?: INVALID_ID_LONG
                        )
                    )
                }

                is AddEditScheduleViewModel.AddEditScheduleEvent.NavigateUpWithResult -> {
                    resultBus.sendResult<AddEditScheduleResult>(event.result)
                    navigator.goBack()
                }
            }
        }

        AddEditScheduleScreen(
            isEditMode = isEditMode,
            snackbarController = snackbarController,
            amountInputState = amountInputState,
            noteInputState = noteInputState,
            state = state,
            actions = viewModel,
            navigateUp = navigator::goBack
        )
    }
}
