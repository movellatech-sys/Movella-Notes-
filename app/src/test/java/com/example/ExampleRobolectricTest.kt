package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.NoteColor
import com.example.data.NotesDatabase
import com.example.data.RoomNotesRepository
import com.example.ui.list.NotesListUiState
import com.example.ui.list.NotesListViewModel
import com.example.util.NoteUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var database: NotesDatabase
  private lateinit var repository: RoomNotesRepository

  @Before
  fun setUp() {
    Dispatchers.setMain(Dispatchers.Unconfined)
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, NotesDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    var fakeClock = 1000L
    repository = RoomNotesRepository(database.noteDao()) { fakeClock++ }
  }

  @After
  fun tearDown() {
    database.close()
    Dispatchers.resetMain()
  }

  @Test
  fun appNameAndZeroPermissionsCompliant() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Movella Notes", context.getString(R.string.app_name))

    val packageInfo =
      context.packageManager.getPackageInfo(
        context.packageName,
        PackageManager.GET_PERMISSIONS,
      )
    val systemPermissions =
      packageInfo.requestedPermissions?.filter { it.startsWith("android.permission.") }.orEmpty()
    assertTrue(
      "App must not request any Android system permissions, found: $systemPermissions",
      systemPermissions.isEmpty(),
    )
  }

  @Test
  fun createPinFilterAndDeleteNotes() = runTest {
    val firstId =
      repository.saveNote(
        id = null,
        title = "Groceries",
        body = "Oat milk, berries, coffee",
        color = NoteColor.SAGE,
        isPinned = false,
      )
    val secondId =
      repository.saveNote(
        id = null,
        title = "Trip Checklist",
        body = "Passport and charger",
        color = NoteColor.TEAL,
        isPinned = true,
      )

    val allNotes = repository.notes.first()
    assertEquals(2, allNotes.size)
    // Pinned note should come first
    assertEquals(secondId, allNotes.first().id)
    assertTrue(allNotes.first().isPinned)

    // Toggle pin on first note and delete second
    repository.togglePin(firstId, currentlyPinned = false)
    repository.deleteNote(secondId)

    val afterUpdate = repository.notes.first()
    assertEquals(1, afterUpdate.size)
    assertEquals(firstId, afterUpdate.first().id)
    assertTrue(afterUpdate.first().isPinned)
  }

  @Test
  fun viewModelSearchAndColorFiltering() = kotlinx.coroutines.runBlocking {
    repository.saveNote(null, "Design Ideas", "Teal palette #0B7F83", NoteColor.TEAL, false)
    repository.saveNote(null, "Book Notes", "Atomic Habits summary", NoteColor.AMBER, true)

    val viewModel = NotesListViewModel(repository)

    kotlinx.coroutines.withTimeout(5_000L) {
      viewModel.onSearchQueryChange("teal")
      val searchState =
        viewModel.uiState
          .filterIsInstance<NotesListUiState.Success>()
          .first { it.searchQuery == "teal" && it.totalNotesCount == 2 }
      assertEquals(0, searchState.pinnedNotes.size)
      assertEquals(1, searchState.otherNotes.size)
      assertEquals("Design Ideas", searchState.otherNotes.first().title)

      viewModel.onSearchQueryChange("")
      viewModel.onColorFilterSelected(NoteColor.AMBER)
      val colorState =
        viewModel.uiState
          .filterIsInstance<NotesListUiState.Success>()
          .first { it.selectedColorFilter == NoteColor.AMBER }
      assertEquals(1, colorState.pinnedNotes.size)
      assertEquals("Book Notes", colorState.pinnedNotes.first().title)
    }
  }

  @Test
  fun shareTextFormatting() {
    assertEquals("Title\n\nBody text", NoteUtils.buildShareText("Title", "Body text"))
    assertEquals("Only Body", NoteUtils.buildShareText("   ", "Only Body"))
    assertEquals("Only Title", NoteUtils.buildShareText("Only Title", ""))
  }

  @Test
  fun editorPersistDraftWithoutExplicitSaveSurvivesDatabaseReopen() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dbName = "test_reopen_notes_${System.currentTimeMillis()}.db"
    var db =
      Room.databaseBuilder(context, NotesDatabase::class.java, dbName)
        .setJournalMode(androidx.room.RoomDatabase.JournalMode.TRUNCATE)
        .allowMainThreadQueries()
        .build()

    try {
      val repo1 = RoomNotesRepository(db.noteDao())
      val editorVm =
        com.example.ui.editor.NoteEditorViewModel(
          noteIdArg = null,
          repository = repo1,
          persistScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined),
        )

      editorVm.updateTitle("Draft Note")
      editorVm.updateBody("Saved before app close")
      editorVm.persistDraftNow()
      kotlinx.coroutines.withTimeout(5_000L) {
        editorVm.uiState.first { !it.hasChanges && it.isExistingNote }
      }

      // Subsequent edit should update the same row, not insert a duplicate
      editorVm.updateBody("Saved before app close (edited)")
      editorVm.persistDraftNow()
      kotlinx.coroutines.withTimeout(5_000L) {
        editorVm.uiState.first { !it.hasChanges }
      }
      db.close()

      // Reopen database as if app was restarted
      db =
        Room.databaseBuilder(context, NotesDatabase::class.java, dbName)
          .setJournalMode(androidx.room.RoomDatabase.JournalMode.TRUNCATE)
          .allowMainThreadQueries()
          .build()
      val reopenedNotes = db.noteDao().observeAllNotes().first()
      assertEquals(1, reopenedNotes.size)
      assertEquals("Draft Note", reopenedNotes.first().title)
      assertEquals("Saved before app close (edited)", reopenedNotes.first().body)
    } finally {
      db.close()
      context.deleteDatabase(dbName)
    }
  }
}
