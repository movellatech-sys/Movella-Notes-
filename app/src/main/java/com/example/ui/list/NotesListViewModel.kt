package com.example.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.NoteColor
import com.example.data.NoteEntity
import com.example.data.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface NotesListUiState {
  data object Loading : NotesListUiState

  data class Success(
    val pinnedNotes: List<NoteEntity>,
    val otherNotes: List<NoteEntity>,
    val searchQuery: String,
    val selectedColorFilter: NoteColor?,
    val totalNotesCount: Int,
  ) : NotesListUiState
}

class NotesListViewModel(
  private val repository: NotesRepository,
) : ViewModel() {

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedColorFilter = MutableStateFlow<NoteColor?>(null)
  val selectedColorFilter: StateFlow<NoteColor?> = _selectedColorFilter.asStateFlow()

  private var recentlyDeletedNote: NoteEntity? = null

  val uiState: StateFlow<NotesListUiState> =
    combine(repository.notes, _searchQuery, _selectedColorFilter) { allNotes, query, colorFilter ->
        val normalizedQuery = query.trim()
        val filtered =
          allNotes.filter { note ->
            val matchesQuery =
              normalizedQuery.isEmpty() ||
                note.title.contains(normalizedQuery, ignoreCase = true) ||
                note.body.contains(normalizedQuery, ignoreCase = true)
            val matchesColor = colorFilter == null || note.color == colorFilter
            matchesQuery && matchesColor
          }
        NotesListUiState.Success(
          pinnedNotes = filtered.filter { it.isPinned },
          otherNotes = filtered.filterNot { it.isPinned },
          searchQuery = query,
          selectedColorFilter = colorFilter,
          totalNotesCount = allNotes.size,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotesListUiState.Loading,
      )

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
  }

  fun clearSearchAndFilters() {
    _searchQuery.value = ""
    _selectedColorFilter.value = null
  }

  fun onColorFilterSelected(color: NoteColor?) {
    _selectedColorFilter.value = if (_selectedColorFilter.value == color) null else color
  }

  fun togglePin(note: NoteEntity) {
    viewModelScope.launch { repository.togglePin(note.id, note.isPinned) }
  }

  fun deleteNote(note: NoteEntity) {
    recentlyDeletedNote = note
    viewModelScope.launch { repository.deleteNote(note.id) }
  }

  fun restoreRecentlyDeletedNote() {
    val noteToRestore = recentlyDeletedNote ?: return
    recentlyDeletedNote = null
    viewModelScope.launch { repository.restoreNote(noteToRestore) }
  }

  class Factory(private val repository: NotesRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return NotesListViewModel(repository) as T
    }
  }
}
