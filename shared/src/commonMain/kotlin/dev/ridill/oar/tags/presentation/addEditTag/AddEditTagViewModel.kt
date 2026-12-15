package dev.ridill.oar.tags.presentation.addEditTag

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.serialization.saved
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.savedstate.serialization.serializers.MutableStateFlowSerializer
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_invalid_tag_name
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.domain.util.capitalizeFirstChar
import dev.ridill.oar.core.ui.util.textAsFlow
import dev.ridill.oar.core.ui.navigation.AddEditTagSheetRoute
import dev.ridill.oar.core.ui.navigation.INVALID_ID_LONG
import dev.ridill.oar.core.ui.theme.SelectableColorsList
import dev.ridill.oar.tags.domain.model.Tag
import dev.ridill.oar.tags.domain.repository.TagsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.nullable

class AddEditTagViewModel internal constructor(
    val route: AddEditTagSheetRoute,
    private val savedStateHandle: SavedStateHandle,
    private val repo: TagsRepository,
    private val eventBus: EventBus<AddEditTagEvent>
) : ViewModel(), AddEditTagActions {

    private val _isLoading = MutableStateFlow(false)
    val isLoading get() = _isLoading.asStateFlow()

    private val _tagInput: MutableStateFlow<Tag> by savedStateHandle.saved(
        serializer = MutableStateFlowSerializer(Tag.serializer()),
        key = TAG_INPUT
    ) { MutableStateFlow(Tag.new(SelectableColorsList.first().toArgb())) }
    val tagInput: StateFlow<Tag> = _tagInput.asStateFlow()
    val nameInputState = savedStateHandle.saveable(
        key = "NAME_INPUT_STATE",
        saver = TextFieldState.Saver,
        init = { TextFieldState() }
    )
    private val _tagInputError: MutableStateFlow<UiText?> by savedStateHandle.saved(
        serializer = MutableStateFlowSerializer(UiText.serializer().nullable),
        key = NEW_TAG_ERROR
    ) { MutableStateFlow(null) }
    val tagInputError: StateFlow<UiText?> = _tagInputError.asStateFlow()

    val showTagDeleteConfirmation = savedStateHandle
        .getStateFlow(SHOW_DELETE_TAG_CONFIRMATION, false)

    val events = eventBus.eventFlow

    init {
        onInit()
        collectNameState()
    }

    private fun onInit() = viewModelScope.launch {
        val tag = repo.getTagById(route.tagId) ?: Tag.new(SelectableColorsList.first().toArgb())
        _tagInput.update { tag }
        if (route.tagId == INVALID_ID_LONG) {
            nameInputState.setTextAndPlaceCursorAtEnd(route.prefilledName.capitalizeFirstChar())
        } else {
            nameInputState.setTextAndPlaceCursorAtEnd(tag.name)
        }
    }

    private fun collectNameState() {
        nameInputState.textAsFlow()
            .onEach {
                _tagInputError.update { null }
            }.launchIn(viewModelScope)
    }

    override fun onColorSelect(color: Color) {
        _tagInput.update { it.copy(colorCode = color.toArgb()) }
    }

    override fun onExclusionChange(excluded: Boolean) {
        _tagInput.update { it.copy(excluded = excluded) }
    }

    override fun onConfirm() {
        viewModelScope.launch {
            val tagInput = tagInput.value
            val name = nameInputState.text.toString().trim()
            if (name.isEmpty()) {
                _tagInputError.update {
                    UiText.StringResource(
                        Res.string.error_invalid_tag_name,
                        isErrorText = true
                    )
                }
                return@launch
            }
            _isLoading.update { true }
            val colorCode = tagInput.colorCode
            val savedId = repo.saveTag(
                name = name,
                colorCode = colorCode,
                id = tagInput.id,
                timestamp = tagInput.createdTimestamp,
                excluded = tagInput.excluded
            )
            _isLoading.update { false }
            eventBus.send(AddEditTagEvent.TagSaved(savedId))
        }
    }

    override fun onDeleteClick() {
        savedStateHandle[SHOW_DELETE_TAG_CONFIRMATION] = true
    }

    override fun onDeleteTagDismiss() {
        savedStateHandle[SHOW_DELETE_TAG_CONFIRMATION] = false
    }

    override fun onDeleteTagConfirm() {
        viewModelScope.launch {
            repo.deleteTagById(route.tagId)
            savedStateHandle[SHOW_DELETE_TAG_CONFIRMATION] = false
            eventBus.send(AddEditTagEvent.TagDeleted)
        }
    }

    sealed interface AddEditTagEvent {
        data class TagSaved(val tagId: Long) : AddEditTagEvent
        data object TagDeleted : AddEditTagEvent
    }
}

private const val TAG_INPUT = "TAG_INPUT"
private const val NEW_TAG_ERROR = "NEW_TAG_ERROR"
private const val SHOW_DELETE_TAG_CONFIRMATION = "SHOW_DELETE_TAG_CONFIRMATION"
