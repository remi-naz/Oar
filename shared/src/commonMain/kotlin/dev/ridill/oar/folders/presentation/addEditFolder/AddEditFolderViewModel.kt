package dev.ridill.oar.folders.presentation.addEditFolder

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.serialization.saved
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.savedstate.serialization.serializers.MutableStateFlowSerializer
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_invalid_folder_name
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.ui.util.textAsFlow
import dev.ridill.oar.core.ui.navigation.AddEditFolderSheetRoute
import dev.ridill.oar.core.ui.navigation.INVALID_ID_LONG
import dev.ridill.oar.folders.domain.model.Folder
import dev.ridill.oar.folders.domain.repository.AddEditFolderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.nullable

class AddEditFolderViewModel internal constructor(
    val route: AddEditFolderSheetRoute,
    private val savedStateHandle: SavedStateHandle,
    private val repo: AddEditFolderRepository,
    private val eventBus: EventBus<AddEditFolderEvent>
) : ViewModel(), AddEditFolderActions {

    private val _isLoading = MutableStateFlow(false)
    val isLoading get() = _isLoading.asStateFlow()

    private val _folderInput: MutableStateFlow<Folder> by savedStateHandle.saved(
        serializer = MutableStateFlowSerializer(Folder.serializer()),
        key = FOLDER_INPUT
    ) { MutableStateFlow(Folder.NEW) }
    val folderInput: StateFlow<Folder> = _folderInput.asStateFlow()
    val folderNameState = savedStateHandle.saveable(
        key = "FOLDER_NAME_STATE",
        saver = TextFieldState.Saver,
        init = { TextFieldState() }
    )
    private val _errorMessage: MutableStateFlow<UiText?> by savedStateHandle.saved(
        serializer = MutableStateFlowSerializer(UiText.serializer().nullable),
        key = ERROR_MESSAGE
    ) { MutableStateFlow(null) }
    val errorMessage: StateFlow<UiText?> = _errorMessage.asStateFlow()

    val events = eventBus.eventFlow

    init {
        onInit()
        collectFolderNameState()
    }

    private fun onInit() = viewModelScope.launch {
        val folderId = route.folderId.takeIf { it != INVALID_ID_LONG }
        val folder = folderId?.let { repo.getFolderDetails(it) } ?: Folder.NEW
        _folderInput.update { folder }
        folderNameState.setTextAndPlaceCursorAtEnd(folder.name)
    }

    private fun collectFolderNameState() {
        folderNameState.textAsFlow()
            .onEach {
                _errorMessage.update { null }
            }.launchIn(viewModelScope)
    }

    override fun onExclusionChange(excluded: Boolean) {
        _folderInput.update { it.copy(excluded = excluded) }
    }

    override fun onConfirm() {
        viewModelScope.launch {
            val input = folderInput.value
            val name = folderNameState.text.trim()
            if (name.isEmpty()) {
                _errorMessage.update {
                    UiText.StringResource(
                        Res.string.error_invalid_folder_name,
                        isErrorText = true
                    )
                }
                return@launch
            }
            _isLoading.update { true }
            val savedId = repo.saveFolder(
                name = name.toString(),
                id = input.id,
                timestamp = input.createdTimestamp,
                excluded = input.excluded
            )
            _isLoading.update { false }
            eventBus.send(AddEditFolderEvent.FolderSaved(savedId))
        }
    }

    sealed interface AddEditFolderEvent {
        data class FolderSaved(val tagId: Long) : AddEditFolderEvent
    }
}

private const val FOLDER_INPUT = "FOLDER_INPUT"
private const val ERROR_MESSAGE = "ERROR_MESSAGE"
