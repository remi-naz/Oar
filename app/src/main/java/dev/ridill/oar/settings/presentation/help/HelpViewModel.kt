package dev.ridill.oar.settings.presentation.help

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_export_logs_failed
import dev.ridill.oar.core.data.logging.LogFileManager
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfigService
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.domain.util.asStateFlow
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HelpViewModel(
    private val remoteConfigService: RemoteConfigService,
    private val logFileManager: LogFileManager,
    private val eventBus: EventBus<HelpEvent>
) : ViewModel(), HelpActions {

    private val websiteUrl = MutableStateFlow<String?>(null)
    private val privacyPolicyUrl = MutableStateFlow<String?>(null)

    val state = combine(
        websiteUrl,
        privacyPolicyUrl
    ) { websiteUrl, privacyPolicyUrl ->
        HelpState(
            websiteUrl = websiteUrl,
            privacyPolicyUrl = privacyPolicyUrl
        )
    }
        .onStart { refreshConfigs() }
        .asStateFlow(viewModelScope, HelpState())

    val events = eventBus.eventFlow

    private var exportLogsJob: Job? = null
    override fun onExportLogsClick() {
        exportLogsJob?.cancel()
        exportLogsJob = viewModelScope.launch {
            try {
                val logsUri = logFileManager.exportLogs()
                eventBus.send(HelpEvent.ShareLogs(logsUri))
            } catch (t: Throwable) {
                t.rethrowIfCoroutineCancellation()
                logE(t) { "Failed to export logs" }
                eventBus.send(
                    HelpEvent.ShowUiMessage(
                        UiText.StringResource(Res.string.error_export_logs_failed, true)
                    )
                )
            }
        }
    }

    private fun refreshConfigs() = viewModelScope.launch {
        val config = remoteConfigService.getConfig()
        websiteUrl.update { config.websiteUrl }
        privacyPolicyUrl.update { config.privacyPolicyUrl }
    }

    sealed interface HelpEvent {
        data class ShowUiMessage(val uiText: UiText) : HelpEvent
        data class ShareLogs(val uri: String) : HelpEvent
    }
}
