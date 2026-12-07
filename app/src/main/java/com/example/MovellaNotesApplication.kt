package com.example

import android.app.Application
import com.example.data.NotesDatabase
import com.example.data.NotesRepository
import com.example.data.RoomNotesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MovellaNotesApplication : Application() {
  val applicationScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  val database: NotesDatabase by lazy { NotesDatabase.getInstance(this) }
  val repository: NotesRepository by lazy { RoomNotesRepository(database.noteDao()) }
}
