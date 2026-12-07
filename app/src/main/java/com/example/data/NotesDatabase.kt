package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class NotesDatabase : RoomDatabase() {
  abstract fun noteDao(): NoteDao

  companion object {
    @Volatile private var instance: NotesDatabase? = null

    fun getInstance(context: Context): NotesDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                NotesDatabase::class.java,
                "movella_notes.db",
              )
              .setJournalMode(JournalMode.TRUNCATE)
              .build()
              .also { instance = it }
        }
  }
}
