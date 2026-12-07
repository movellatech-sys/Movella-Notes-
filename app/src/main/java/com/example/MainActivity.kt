package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.editor.NoteEditorScreen
import com.example.ui.editor.NoteEditorViewModel
import com.example.ui.list.NotesListScreen
import com.example.ui.list.NotesListViewModel
import com.example.ui.theme.MovellaNotesTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { MovellaNotesTheme { MovellaNotesApp() } }
  }
}

object Routes {
  const val NOTES_LIST = "notes_list"
  const val NOTE_EDITOR = "note_editor"
  const val ARG_NOTE_ID = "noteId"
  const val NOTE_EDITOR_PATTERN = "$NOTE_EDITOR?$ARG_NOTE_ID={$ARG_NOTE_ID}"

  fun editorRoute(noteId: Long? = null): String {
    return if (noteId == null || noteId <= 0L) {
      NOTE_EDITOR
    } else {
      "$NOTE_EDITOR?$ARG_NOTE_ID=$noteId"
    }
  }
}

@Composable
fun MovellaNotesApp() {
  val navController = rememberNavController()
  val app = LocalContext.current.applicationContext as MovellaNotesApplication
  val repository = app.repository
  var pendingListMessage by remember { mutableStateOf<String?>(null) }

  NavHost(
    navController = navController,
    startDestination = Routes.NOTES_LIST,
  ) {
    composable(route = Routes.NOTES_LIST) {
      val listViewModel: NotesListViewModel =
        viewModel(factory = NotesListViewModel.Factory(repository))
      NotesListScreen(
        viewModel = listViewModel,
        pendingMessage = pendingListMessage,
        onPendingMessageShown = { pendingListMessage = null },
        onCreateNote = { navController.navigate(Routes.editorRoute(null)) },
        onOpenNote = { noteId -> navController.navigate(Routes.editorRoute(noteId)) },
      )
    }

    composable(
      route = Routes.NOTE_EDITOR_PATTERN,
      arguments =
        listOf(
          navArgument(Routes.ARG_NOTE_ID) {
            type = NavType.LongType
            defaultValue = -1L
          },
        ),
    ) { backStackEntry ->
      val rawId = backStackEntry.arguments?.getLong(Routes.ARG_NOTE_ID) ?: -1L
      val noteId = rawId.takeIf { it > 0L }
      val editorViewModel: NoteEditorViewModel =
        viewModel(factory = NoteEditorViewModel.Factory(noteId, repository, app.applicationScope))

      NoteEditorScreen(
        viewModel = editorViewModel,
        onNavigateBack = { message ->
          if (!message.isNullOrBlank()) {
            pendingListMessage = message
          }
          navController.popBackStack()
        },
      )
    }
  }
}
