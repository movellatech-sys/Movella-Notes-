package com.example.ui.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.NoteColor
import com.example.data.NoteEntity
import com.example.ui.theme.noteCardColors
import com.example.util.NoteUtils
import kotlinx.coroutines.launch

@Composable
fun NotesListScreen(
  viewModel: NotesListViewModel,
  pendingMessage: String?,
  onPendingMessageShown: () -> Unit,
  onCreateNote: () -> Unit,
  onOpenNote: (Long) -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  val noteDeletedText = stringResource(R.string.snackbar_note_deleted)
  val undoText = stringResource(R.string.snackbar_undo)
  val pinnedText = stringResource(R.string.snackbar_note_pinned)
  val unpinnedText = stringResource(R.string.snackbar_note_unpinned)

  LaunchedEffect(pendingMessage) {
    if (!pendingMessage.isNullOrBlank()) {
      snackbarHostState.showSnackbar(pendingMessage)
      onPendingMessageShown()
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = onCreateNote,
        icon = {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
          )
        },
        text = {
          Text(
            text = stringResource(R.string.new_note_label),
            style = MaterialTheme.typography.labelLarge,
          )
        },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(18.dp),
        modifier =
          Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
            .testTag("new_note_fab"),
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      val columnCount =
        when {
          maxWidth >= 900.dp -> 3
          maxWidth >= 600.dp -> 2
          else -> 1
        }

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .widthIn(max = 1040.dp)
            .align(Alignment.TopCenter),
      ) {
        NotesHeader()

        when (val state = uiState) {
          NotesListUiState.Loading -> {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          }

          is NotesListUiState.Success -> {
            NotesSearchBar(
              query = state.searchQuery,
              onQueryChange = viewModel::onSearchQueryChange,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            ColorFilterRow(
              selectedColor = state.selectedColorFilter,
              onSelectColor = viewModel::onColorFilterSelected,
              modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            val hasResults =
              state.pinnedNotes.isNotEmpty() || state.otherNotes.isNotEmpty()

            if (!hasResults) {
              if (state.totalNotesCount == 0) {
                EmptyNotesState(
                  onCreateNote = onCreateNote,
                  modifier = Modifier.fillMaxSize().padding(24.dp),
                )
              } else {
                EmptySearchState(
                  onClearFilters = viewModel::clearSearchAndFilters,
                  modifier = Modifier.fillMaxSize().padding(24.dp),
                )
              }
            } else {
              LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(columnCount),
                modifier = Modifier.fillMaxSize().testTag("notes_grid"),
                contentPadding =
                  PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 104.dp,
                  ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalItemSpacing = 12.dp,
              ) {
                if (state.pinnedNotes.isNotEmpty()) {
                  item(span = StaggeredGridItemSpan.FullLine, key = "header_pinned") {
                    SectionHeader(
                      title = stringResource(R.string.section_pinned),
                      isPinnedHeader = true,
                    )
                  }
                  items(
                    items = state.pinnedNotes,
                    key = { "note_${it.id}" },
                  ) { note ->
                    NoteCard(
                      note = note,
                      onClick = { onOpenNote(note.id) },
                      onTogglePin = {
                        val wasPinned = note.isPinned
                        viewModel.togglePin(note)
                        scope.launch {
                          snackbarHostState.currentSnackbarData?.dismiss()
                          snackbarHostState.showSnackbar(
                            message = if (wasPinned) unpinnedText else pinnedText,
                            duration = SnackbarDuration.Short,
                          )
                        }
                      },
                      onShare = {
                        NoteUtils.shareNoteAsPlainText(
                          context = context,
                          title = note.title,
                          body = note.body,
                        )
                      },
                      onDelete = {
                        viewModel.deleteNote(note)
                        scope.launch {
                          snackbarHostState.currentSnackbarData?.dismiss()
                          val result =
                            snackbarHostState.showSnackbar(
                              message = noteDeletedText,
                              actionLabel = undoText,
                              duration = SnackbarDuration.Short,
                            )
                          if (result == SnackbarResult.ActionPerformed) {
                            viewModel.restoreRecentlyDeletedNote()
                          }
                        }
                      },
                    )
                  }
                }

                if (state.otherNotes.isNotEmpty()) {
                  if (state.pinnedNotes.isNotEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine, key = "header_others") {
                      SectionHeader(
                        title = stringResource(R.string.section_others),
                        isPinnedHeader = false,
                        modifier = Modifier.padding(top = 8.dp),
                      )
                    }
                  }
                  items(
                    items = state.otherNotes,
                    key = { "note_${it.id}" },
                  ) { note ->
                    NoteCard(
                      note = note,
                      onClick = { onOpenNote(note.id) },
                      onTogglePin = {
                        val wasPinned = note.isPinned
                        viewModel.togglePin(note)
                        scope.launch {
                          snackbarHostState.currentSnackbarData?.dismiss()
                          snackbarHostState.showSnackbar(
                            message = if (wasPinned) unpinnedText else pinnedText,
                            duration = SnackbarDuration.Short,
                          )
                        }
                      },
                      onShare = {
                        NoteUtils.shareNoteAsPlainText(
                          context = context,
                          title = note.title,
                          body = note.body,
                        )
                      },
                      onDelete = {
                        viewModel.deleteNote(note)
                        scope.launch {
                          snackbarHostState.currentSnackbarData?.dismiss()
                          val result =
                            snackbarHostState.showSnackbar(
                              message = noteDeletedText,
                              actionLabel = undoText,
                              duration = SnackbarDuration.Short,
                            )
                          if (result == SnackbarResult.ActionPerformed) {
                            viewModel.restoreRecentlyDeletedNote()
                          }
                        }
                      },
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NotesHeader() {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    Surface(
      shape = RoundedCornerShape(50),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = stringResource(R.string.privacy_badge_local),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
    }
  }
}

@Composable
private fun NotesSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  Surface(
    modifier = modifier.heightIn(min = 56.dp),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    TextField(
      value = query,
      onValueChange = onQueryChange,
      modifier = Modifier.fillMaxWidth().testTag("search_notes_input"),
      placeholder = {
        Text(
          text = stringResource(R.string.search_notes_placeholder),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      trailingIcon = {
        AnimatedVisibility(
          visible = query.isNotEmpty(),
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          IconButton(
            onClick = { onQueryChange("") },
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.clear_search_description),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      },
      singleLine = true,
      textStyle = MaterialTheme.typography.bodyLarge,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
      keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
      colors =
        TextFieldDefaults.colors(
          focusedContainerColor = Color.Transparent,
          unfocusedContainerColor = Color.Transparent,
          disabledContainerColor = Color.Transparent,
          focusedIndicatorColor = Color.Transparent,
          unfocusedIndicatorColor = Color.Transparent,
          disabledIndicatorColor = Color.Transparent,
        ),
    )
  }
}

@Composable
private fun ColorFilterRow(
  selectedColor: NoteColor?,
  onSelectColor: (NoteColor?) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier,
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    item(key = "filter_all") {
      val selected = selectedColor == null
      FilterChip(
        selected = selected,
        onClick = { onSelectColor(null) },
        label = {
          Text(
            text = stringResource(R.string.all_colors_filter),
            style = MaterialTheme.typography.labelLarge,
          )
        },
        modifier =
          Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("filter_chip_all"),
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
      )
    }

    items(NoteColor.entries, key = { it.storageKey }) { color ->
      val selected = selectedColor == color
      val palette = noteCardColors(color)
      FilterChip(
        selected = selected,
        onClick = { onSelectColor(color) },
        leadingIcon = {
          Box(
            modifier =
              Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(palette.swatch)
                .border(
                  width = 1.dp,
                  color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                  shape = CircleShape,
                ),
          )
        },
        label = {
          Text(
            text = stringResource(color.labelRes),
            style = MaterialTheme.typography.labelLarge,
          )
        },
        modifier =
          Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("filter_chip_${color.storageKey}"),
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
      )
    }
  }
}

@Composable
private fun SectionHeader(
  title: String,
  isPinnedHeader: Boolean,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (isPinnedHeader) {
      Icon(
        imageVector = Icons.Filled.PushPin,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
    }
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
  }
}

@Composable
private fun NoteCard(
  note: NoteEntity,
  onClick: () -> Unit,
  onTogglePin: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  val cardColors = noteCardColors(note.color)
  val formattedTime =
    remember(note.updatedAt) { NoteUtils.formatTimestamp(note.updatedAt) }
  val canShare = note.title.isNotBlank() || note.body.isNotBlank()

  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("note_card_${note.id}"),
    shape = RoundedCornerShape(18.dp),
    color = cardColors.container,
    border = BorderStroke(1.dp, cardColors.border),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (note.color != NoteColor.DEFAULT) {
          Box(
            modifier =
              Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(cardColors.swatch),
          )
          Spacer(modifier = Modifier.width(8.dp))
        }

        Text(
          text = note.title.ifBlank { stringResource(R.string.untitled_note) },
          style =
            MaterialTheme.typography.titleMedium.copy(
              fontStyle = if (note.title.isBlank()) FontStyle.Italic else FontStyle.Normal,
            ),
          color =
            if (note.title.isBlank()) {
              MaterialTheme.colorScheme.onSurfaceVariant
            } else {
              MaterialTheme.colorScheme.onSurface
            },
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )

        IconButton(
          onClick = onTogglePin,
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .testTag("pin_button_${note.id}"),
        ) {
          Icon(
            imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
            contentDescription =
              stringResource(
                if (note.isPinned) R.string.action_unpin else R.string.action_pin,
              ),
            tint =
              if (note.isPinned) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
          )
        }
      }

      if (note.body.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = note.body,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 6,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(end = 8.dp),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.edited_prefix, formattedTime),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onShare,
            enabled = canShare,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("share_button_${note.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = stringResource(R.string.action_share),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          IconButton(
            onClick = onDelete,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("delete_button_${note.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = stringResource(R.string.action_delete),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyNotesState(
  onCreateNote: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      tonalElevation = 2.dp,
    ) {
      Image(
        painter = painterResource(id = R.drawable.empty_notes_art_1796473287821),
        contentDescription = stringResource(R.string.empty_notes_illustration_description),
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(width = 220.dp, height = 165.dp),
      )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
      text = stringResource(R.string.empty_notes_title),
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = stringResource(R.string.empty_notes_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.widthIn(max = 340.dp),
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
      onClick = onCreateNote,
      modifier =
        Modifier
          .defaultMinSize(minWidth = 160.dp, minHeight = 52.dp)
          .testTag("empty_create_note_button"),
      shape = RoundedCornerShape(16.dp),
    ) {
      Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.new_note_label),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

@Composable
private fun EmptySearchState(
  onClearFilters: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.SearchOff,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(56.dp),
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = stringResource(R.string.empty_search_title),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.empty_search_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.widthIn(max = 300.dp),
    )
    Spacer(modifier = Modifier.height(20.dp))
    OutlinedButton(
      onClick = onClearFilters,
      modifier =
        Modifier
          .defaultMinSize(minWidth = 140.dp, minHeight = 48.dp)
          .testTag("clear_filters_button"),
      shape = RoundedCornerShape(16.dp),
    ) {
      Text(
        text = stringResource(R.string.all_colors_filter),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}
