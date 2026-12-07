package com.example.data

import kotlinx.coroutines.flow.Flow

interface NotesRepository {
  val notes: Flow<List<NoteEntity>>

  suspend fun getNoteById(id: Long): NoteEntity?

  suspend fun saveNote(
    id: Long?,
    title: String,
    body: String,
    color: NoteColor,
    isPinned: Boolean,
    createdAt: Long? = null,
  ): Long

  suspend fun restoreNote(note: NoteEntity): Long

  suspend fun togglePin(id: Long, currentlyPinned: Boolean)

  suspend fun deleteNote(id: Long)
}

class RoomNotesRepository(
  private val noteDao: NoteDao,
  private val clock: () -> Long = System::currentTimeMillis,
) : NotesRepository {
  override val notes: Flow<List<NoteEntity>> = noteDao.observeAllNotes()

  override suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getNoteById(id)

  override suspend fun saveNote(
    id: Long?,
    title: String,
    body: String,
    color: NoteColor,
    isPinned: Boolean,
    createdAt: Long?,
  ): Long {
    val now = clock()
    val entity =
      NoteEntity(
        id = id ?: 0L,
        title = title.trimEnd(),
        body = body.trimEnd(),
        colorKey = color.storageKey,
        isPinned = isPinned,
        createdAt = createdAt ?: now,
        updatedAt = now,
      )
    return noteDao.upsertNote(entity)
  }

  override suspend fun restoreNote(note: NoteEntity): Long = noteDao.upsertNote(note)

  override suspend fun togglePin(id: Long, currentlyPinned: Boolean) {
    noteDao.updatePinned(id = id, isPinned = !currentlyPinned, updatedAt = clock())
  }

  override suspend fun deleteNote(id: Long) {
    noteDao.deleteNoteById(id)
  }
}
