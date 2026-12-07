package com.example.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.NoteColor
import com.example.ui.theme.noteCardColors
import com.example.util.NoteUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
  viewModel: NoteEditorViewModel,
  onNavigateBack: (snackMessage: String?) -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var showDeleteDialog by remember { mutableStateOf(false) }

  DisposableEffect(lifecycleOwner) {
    val observer =
      LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
          viewModel.persistDraftNow()
        }
      }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val emptyDiscardedMessage = stringResource(R.string.snackbar_empty_note_discarded)
  val deletedMessage = stringResource(R.string.snackbar_note_deleted)

  val activeColors = noteCardColors(uiState.color)
  val animatedBackground by
    animateColorAsState(
      targetValue =
        if (uiState.color == NoteColor.DEFAULT) {
          MaterialTheme.colorScheme.background
        } else {
          activeColors.container
        },
      label = "editor_bg_color",
    )

  val handleSaveAndBack = {
    viewModel.saveAndExit { wasEmptyDiscarded ->
      onNavigateBack(if (wasEmptyDiscarded) emptyDiscardedMessage else null)
    }
  }

  BackHandler(enabled = true) { handleSaveAndBack() }

  if (showDeleteDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = {
        Text(
          text = stringResource(R.string.delete_dialog_title),
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.delete_dialog_message),
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteDialog = false
            viewModel.deleteAndExit { onNavigateBack(deletedMessage) }
          },
          colors =
            ButtonDefaults.textButtonColors(
              contentColor = MaterialTheme.colorScheme.error,
            ),
          modifier =
            Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("confirm_delete_button"),
        ) {
          Text(stringResource(R.string.delete_confirm))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDeleteDialog = false },
          modifier =
            Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cancel_delete_button"),
        ) {
          Text(stringResource(R.string.delete_cancel))
        }
      },
    )
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = animatedBackground,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {},
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
          ),
        navigationIcon = {
          IconButton(
            onClick = handleSaveAndBack,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("editor_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.action_back),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        },
        actions = {
          IconButton(
            onClick = viewModel::togglePinned,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("editor_pin_button"),
          ) {
            Icon(
              imageVector =
                if (uiState.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
              contentDescription =
                stringResource(
                  if (uiState.isPinned) R.string.action_unpin else R.string.action_pin,
                ),
              tint =
                if (uiState.isPinned) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
          }

          IconButton(
            onClick = {
              NoteUtils.shareNoteAsPlainText(
                context = context,
                title = uiState.title,
                body = uiState.body,
              )
            },
            enabled = uiState.canShare,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("editor_share_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = stringResource(R.string.action_share),
              tint =
                if (uiState.canShare) {
                  MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                },
            )
          }

          IconButton(
            onClick = {
              if (uiState.isExistingNote) {
                showDeleteDialog = true
              } else {
                viewModel.deleteAndExit { onNavigateBack(null) }
              }
            },
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("editor_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = stringResource(R.string.action_delete),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Spacer(modifier = Modifier.width(4.dp))

          FilledTonalIconButton(
            onClick = handleSaveAndBack,
            colors =
              IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier =
              Modifier
                .padding(end = 8.dp)
                .minimumInteractiveComponentSize()
                .testTag("editor_save_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = stringResource(R.string.action_save),
            )
          }
        },
      )
    },
    bottomBar = {
      ColorPickerBottomBar(
        selectedColor = uiState.color,
        onSelectColor = viewModel::updateColor,
      )
    },
  ) { innerPadding ->
    if (!uiState.isLoaded) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
    } else {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .imePadding(),
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxSize()
              .widthIn(max = 720.dp)
              .align(Alignment.TopCenter)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
          if (uiState.updatedAt != null || uiState.isPinned) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              uiState.updatedAt?.let { timestamp ->
                Text(
                  text =
                    stringResource(
                      R.string.edited_prefix,
                      NoteUtils.formatTimestamp(timestamp),
                    ),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              if (uiState.isPinned) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.PushPin,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(12.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = stringResource(R.string.pinned_badge),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                }
              }
            }
          }

          val transparentColors =
            TextFieldDefaults.colors(
              focusedContainerColor = Color.Transparent,
              unfocusedContainerColor = Color.Transparent,
              disabledContainerColor = Color.Transparent,
              focusedIndicatorColor = Color.Transparent,
              unfocusedIndicatorColor = Color.Transparent,
              disabledIndicatorColor = Color.Transparent,
            )

          TextField(
            value = uiState.title,
            onValueChange = viewModel::updateTitle,
            modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
            placeholder = {
              Text(
                text = stringResource(R.string.note_title_placeholder),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
              )
            },
            textStyle =
              MaterialTheme.typography.headlineSmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
              ),
            keyboardOptions =
              KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
              ),
            colors = transparentColors,
          )

          TextField(
            value = uiState.body,
            onValueChange = viewModel::updateBody,
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp)
                .testTag("note_body_input"),
            placeholder = {
              Text(
                text = stringResource(R.string.note_body_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
              )
            },
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
              ),
            keyboardOptions =
              KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
              ),
            colors = transparentColors,
          )

          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }
  }
}

@Composable
private fun ColorPickerBottomBar(
  selectedColor: NoteColor,
  onSelectColor: (NoteColor) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
    tonalElevation = 2.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    ) {
      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items(NoteColor.entries, key = { it.storageKey }) { color ->
          val palette = noteCardColors(color)
          val isSelected = selectedColor == color
          val label = stringResource(color.labelRes)

          Box(
            modifier =
              Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(
                  role = Role.RadioButton,
                  onClickLabel = label,
                  onClick = { onSelectColor(color) },
                )
                .testTag("color_option_${color.storageKey}"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier
                  .size(34.dp)
                  .clip(CircleShape)
                  .background(palette.swatch)
                  .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color =
                      if (isSelected) {
                        MaterialTheme.colorScheme.primary
                      } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                      },
                    shape = CircleShape,
                  ),
              contentAlignment = Alignment.Center,
            ) {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = label,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
