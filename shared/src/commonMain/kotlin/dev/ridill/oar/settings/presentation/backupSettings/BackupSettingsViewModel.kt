package dev.ridill.oar.settings.presentation.backupSettings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ridill.oar.core.domain.util.combineTuple
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.backup_complete
import dev.ridill.oar.shared.resources.encryption_password_updated
import dev.ridill.oar.shared.resources.error_app_data_backup_failed
import dev.ridill.oar.shared.resources.error_backup_failed_will_retry
import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.account.domain.service.AuthorizationResolution
import dev.ridill.oar.account.domain.service.AuthorizationResponse
import dev.ridill.oar.account.domain.service.AuthorizationService
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.domain.util.asStateFlow
import dev.ridill.oar.core.domain.util.logD
import dev.ridill.oar.settings.domain.backup.BackupWorkStatus
import dev.ridill.oar.settings.domain.modal.BackupInterval
import dev.ridill.oar.settings.domain.repositoty.BackupSettingsRepository
import dev.ridill.oar.settings.presentation.backupEncryption.ENCRYPTION_PASSWORD_UPDATED
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BackupSettingsViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val backupSettingsRepo: BackupSettingsRepository,
    private val authRepo: AuthRepository,
    private val eventBus: EventBus<BackupSettingsEvent>
) : ViewModel(), BackupSettingsActions {

    private val userEmail = authRepo.getAuthState()
        .mapLatest {
            if (it is AuthState.Authenticated) it.account.email
            else null
        }
        .distinctUntilChanged()

    private val backupInterval = MutableStateFlow(BackupInterval.MANUAL)

    private val showBackupIntervalSelection = savedStateHandle
        .getStateFlow(SHOW_BACKUP_INTERVAL_SELECTION, false)

    private val lastBackupDateTime = backupSettingsRepo.getLastBackupTime()
        .distinctUntilChanged()

    private val isImmediateBackupRunning = MutableStateFlow(false)
    private val isPeriodicBackupRunning = MutableStateFlow(false)

    // Both jobs report separately; one finishing must not hide the other's progress
    private val isBackupRunning = combine(
        isImmediateBackupRunning,
        isPeriodicBackupRunning
    ) { immediate, periodic -> immediate || periodic }

    private val isEncryptionPasswordAvailable = backupSettingsRepo.isEncryptionPasswordAvailable()

    private val fatalBackupError = backupSettingsRepo.getFatalBackupError()

    val state = combineTuple(
        userEmail,
        backupInterval,
        showBackupIntervalSelection,
        lastBackupDateTime,
        isBackupRunning,
        isEncryptionPasswordAvailable,
        fatalBackupError,
    ).mapLatest { (
                      userEmail,
                      backupInterval,
                      showBackupIntervalSelection,
                      lastBackupDateTime,
                      isBackupRunning,
                      isEncryptionPasswordAvailable,
                      fatalBackupError,

                  ) ->
        BackupSettingsState(
            userEmail = userEmail,
            backupInterval = backupInterval,
            showBackupIntervalSelection = showBackupIntervalSelection,
            lastBackupDateTime = lastBackupDateTime,
            isBackupRunning = isBackupRunning,
            isEncryptionPasswordAvailable = isEncryptionPasswordAvailable,
            fatalBackupError = fatalBackupError,
        )
    }.asStateFlow(viewModelScope, BackupSettingsState())

    val events = eventBus.eventFlow

    init {
        collectImmediateBackupWorkInfo()
        collectPeriodicBackupWorkInfo()
    }

    // Set while a run observed on this screen has not reported its outcome yet.
    // Prevents showing the output of a run that finished before the screen was opened,
    // and showing the same outcome twice when WorkInfo is re-emitted.
    private var awaitingImmediateBackupOutcome: Boolean = false

    private fun collectImmediateBackupWorkInfo() = viewModelScope.launch {
        backupSettingsRepo.getImmediateBackupWorkInfo().collectLatest { info ->
            logD { "Immediate Backup Work Info - $info" }
            val state = info?.state
            isImmediateBackupRunning.update { state == BackupWorkStatus.State.RUNNING }

            when (state) {
                BackupWorkStatus.State.RUNNING -> awaitingImmediateBackupOutcome = true

                // A run that returned Result.retry() goes back to ENQUEUED
                BackupWorkStatus.State.ENQUEUED -> if (awaitingImmediateBackupOutcome) {
                    awaitingImmediateBackupOutcome = false
                    showUiMessage(UiText.StringResource(Res.string.error_backup_failed_will_retry))
                }

                BackupWorkStatus.State.SUCCEEDED -> if (awaitingImmediateBackupOutcome) {
                    awaitingImmediateBackupOutcome = false
                    showUiMessage(
                        info.outputMessage()
                            ?: UiText.StringResource(Res.string.backup_complete)
                    )
                }

                BackupWorkStatus.State.FAILED -> if (awaitingImmediateBackupOutcome) {
                    awaitingImmediateBackupOutcome = false
                    showUiMessage(
                        info.outputMessage()
                            ?: UiText.StringResource(Res.string.error_app_data_backup_failed)
                    )
                }

                else -> awaitingImmediateBackupOutcome = false
            }
        }
    }

    private fun BackupWorkStatus.outputMessage(): UiText? =
        outputMessage?.let { UiText.DynamicString(it) }

    private suspend fun showUiMessage(uiText: UiText) {
        eventBus.send(BackupSettingsEvent.ShowUiMessage(uiText))
    }

    private fun collectPeriodicBackupWorkInfo() = viewModelScope.launch {
        backupSettingsRepo.getPeriodicBackupWorkInfo().collectLatest { info ->
            updateBackupInterval(info)
            logD { "Periodic Backup Work Info - $info" }
            isPeriodicBackupRunning.update {
                info?.state == BackupWorkStatus.State.RUNNING
            }
        }
    }

    private fun updateBackupInterval(info: BackupWorkStatus?) = viewModelScope.launch {
        val interval = if (info?.state == BackupWorkStatus.State.CANCELLED)
            BackupInterval.MANUAL
        else info?.interval
        backupInterval.update { interval ?: BackupInterval.MANUAL }
    }

    override fun onBackupIntervalPreferenceClick() {
        viewModelScope.launch {
            val isEncryptionPasswordAvailable = isEncryptionPasswordAvailable.first()
            if (!isEncryptionPasswordAvailable) {
                eventBus.send(BackupSettingsEvent.NavigateToBackupEncryptionScreen)
                return@launch
            }
            savedStateHandle[SHOW_BACKUP_INTERVAL_SELECTION] = true
        }
    }

    override fun onBackupIntervalSelected(interval: BackupInterval) {
        viewModelScope.launch {
            savedStateHandle[SHOW_BACKUP_INTERVAL_SELECTION] = false
            backupSettingsRepo.updateBackupIntervalAndScheduleJob(interval)
        }
    }

    override fun onBackupIntervalSelectionDismiss() {
        savedStateHandle[SHOW_BACKUP_INTERVAL_SELECTION] = false
    }

    override fun onBackupNowClick() {
        viewModelScope.launch {
            val isEncryptionPasswordAvailable = isEncryptionPasswordAvailable.first()
            if (!isEncryptionPasswordAvailable) {
                eventBus.send(BackupSettingsEvent.NavigateToBackupEncryptionScreen)
                return@launch
            }
            when (val result = authRepo.authorizeUserAccount()) {
                is Result.Error -> {
                    when (result.error) {
                        AuthorizationService.AuthorizationError.NEEDS_RESOLUTION -> {
                            result.data?.let {
                                eventBus.send(BackupSettingsEvent.StartAuthorizationFlow(it))
                            }
                        }

                        AuthorizationService.AuthorizationError.AUTHORIZATION_FAILED -> {
                            eventBus.send(BackupSettingsEvent.ShowUiMessage(result.message))
                        }
                    }
                }

                is Result.Success -> {
                    backupSettingsRepo.runImmediateBackupJob()
                }
            }
        }
    }

    fun onAuthorizationResult(response: AuthorizationResponse) = viewModelScope.launch {
        when (val result = authRepo.decodeAuthorizationResult(response)) {
            is Result.Error -> {
                eventBus.send(BackupSettingsEvent.ShowUiMessage(result.message))
            }

            is Result.Success -> Unit
        }
    }

    override fun onEncryptionPreferenceClick() {
        viewModelScope.launch {
            eventBus.send(BackupSettingsEvent.NavigateToBackupEncryptionScreen)
        }
    }

    fun onDestinationResult(result: String) {
        viewModelScope.launch {
            when (result) {
                ENCRYPTION_PASSWORD_UPDATED -> {
                    eventBus.send(BackupSettingsEvent.ShowUiMessage(UiText.StringResource(Res.string.encryption_password_updated)))
                    val interval = backupInterval.first()
                    backupSettingsRepo.runBackupJob(interval)
                }

                else -> Unit
            }
        }
    }

    sealed interface BackupSettingsEvent {
        data class ShowUiMessage(val uiText: UiText) : BackupSettingsEvent
        data object NavigateToBackupEncryptionScreen : BackupSettingsEvent
        data class StartAuthorizationFlow(val resolution: AuthorizationResolution) : BackupSettingsEvent
    }
}

private const val SHOW_BACKUP_INTERVAL_SELECTION = "SHOW_BACKUP_INTERVAL_SELECTION"