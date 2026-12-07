package com.example.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.NoteColor
import com.example.data.NotesRepository
import com.example.util.NoteUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class NoteEditorUiState(
  val noteId: Long? = null,
  val title: String = "",
  val body: String = "",
  val color: NoteColor = NoteColor.DEFAULT,
  val isPinned: Boolean = false,
  val createdAt: Long? = null,
  val updatedAt: Long? = null,
  val isLoaded: Boolean = false,
  val hasChanges: Boolean = false,
) {
  val isExistingNote: Boolean
    get() = noteId != null && noteId > 0L

  val canShare: Boolean
    get() = title.isNotBlank() || body.isNotBlank()
}

class NoteEditorViewModel(
  private val noteIdArg: Long?,
  private val repository: NotesRepository,
  private val persistScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : ViewModel() {

  private val _uiState = MutableStateFlow(NoteEditorUiState())
  val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

  private val saveMutex = Mutex()
  private var autoSaveJob: Job? = null
  private var isSavingOrExiting = false
  private var isDeleted = false

  init {
    loadNote()
  }

  private fun loadNote() {
    val targetId = noteIdArg?.takeIf { it > 0L }
    if (targetId == null) {
      _uiState.update { it.copy(isLoaded = true) }
      return
    }

    viewModelScope.launch {
      val existing = repository.getNoteById(targetId)
      if (existing != null) {
        _uiState.value =
          NoteEditorUiState(
            noteId = existing.id,
            title = existing.title,
            body = existing.body,
            color = existing.color,
            isPinned = existing.isPinned,
            createdAt = existing.createdAt,
            updatedAt = existing.updatedAt,
            isLoaded = true,
            hasChanges = false,
          )
      } else {
        _uiState.update { it.copy(isLoaded = true) }
      }
    }
  }

  fun updateTitle(title: String) {
    _uiState.update { it.copy(title = title, hasChanges = true) }
    scheduleAutoSave()
  }

  fun updateBody(body: String) {
    _uiState.update { it.copy(body = body, hasChanges = true) }
    scheduleAutoSave()
  }

  fun updateColor(color: NoteColor) {
    _uiState.update { it.copy(color = color, hasChanges = true) }
    persistDraftNow()
  }

  fun togglePinned() {
    _uiState.update { it.copy(isPinned = !it.isPinned, hasChanges = true) }
    persistDraftNow()
  }

  fun buildShareText(): String {
    val state = _uiState.value
    return NoteUtils.buildShareText(state.title, state.body)
  }

  private fun scheduleAutoSave() {
    autoSaveJob?.cancel()
    autoSaveJob =
      viewModelScope.launch {
        delay(350L)
        persistDraftInternal()
      }
  }

  fun persistDraftNow() {
    if (isSavingOrExiting || isDeleted) return
    autoSaveJob?.cancel()
    persistScope.launch { persistDraftInternal() }
  }

  private suspend fun persistDraftInternal() {
    saveMutex.withLock {
      if (isDeleted) return
      val state = _uiState.value
      if (!state.isLoaded || !state.hasChanges) return
      if (state.title.isBlank() && state.body.isBlank()) return

      val savedId =
        withContext(NonCancellable) {
          repository.saveNote(
            id = state.noteId,
            title = state.title,
            body = state.body,
            color = state.color,
            isPinned = state.isPinned,
            createdAt = state.createdAt,
          )
        }
      val now = System.currentTimeMillis()
      _uiState.update { current ->
        val stillMatchesSaved =
          current.title == state.title &&
            current.body == state.body &&
            current.color == state.color &&
            current.isPinned == state.isPinned
        current.copy(
          noteId = savedId,
          createdAt = current.createdAt ?: now,
          updatedAt = now,
          hasChanges = !stillMatchesSaved,
        )
      }
    }
  }

  fun saveAndExit(onFinished: (wasEmptyDiscarded: Boolean) -> Unit) {
    if (isSavingOrExiting) return
    isSavingOrExiting = true
    autoSaveJob?.cancel()

    viewModelScope.launch {
      var wasDiscarded = false
      saveMutex.withLock {
        val state = _uiState.value
        val isCompletelyEmpty = state.title.isBlank() && state.body.isBlank()

        if (isCompletelyEmpty) {
          if (state.isExistingNote) {
            withContext(NonCancellable) { repository.deleteNote(state.noteId!!) }
          }
          wasDiscarded = true
        } else if (!state.isExistingNote || state.hasChanges) {
          withContext(NonCancellable) {
            repository.saveNote(
              id = state.noteId,
              title = state.title,
              body = state.body,
              color = state.color,
              isPinned = state.isPinned,
              createdAt = state.createdAt,
            )
          }
        }
      }
      onFinished(wasDiscarded)
    }
  }

  fun deleteAndExit(onDeleted: () -> Unit) {
    if (isSavingOrExiting) return
    isSavingOrExiting = true
    isDeleted = true
    autoSaveJob?.cancel()

    viewModelScope.launch {
      saveMutex.withLock {
        val existingId = _uiState.value.noteId
        if (existingId != null && existingId > 0L) {
          withContext(NonCancellable) { repository.deleteNote(existingId) }
        }
      }
      onDeleted()
    }
  }

  override fun onCleared() {
    super.onCleared()
    if (!isSavingOrExiting && !isDeleted) {
      persistScope.launch { persistDraftInternal() }
    }
  }

  class Factory(
    private val noteId: Long?,
    private val repository: NotesRepository,
    private val persistScope: CoroutineScope,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return NoteEditorViewModel(noteId, repository, persistScope) as T
    }
  }
}
