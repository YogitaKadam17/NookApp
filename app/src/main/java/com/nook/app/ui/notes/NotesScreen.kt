package com.nook.app.ui.notes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nook.app.R
import com.nook.app.ui.components.NookDeleteDialog
import com.nook.app.ui.components.nookLongPressDelete
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.Cream2
import com.nook.app.ui.theme.DmSans
import com.nook.app.ui.theme.Ink
import com.nook.app.ui.theme.Ink2
import com.nook.app.ui.theme.Ink3
import com.nook.app.ui.theme.Lora
import com.nook.app.ui.theme.Mauve

@Composable
fun NotesScreen(
    onNavigateToEditor: (Long) -> Unit,
    viewModel: NotesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.write_editor_screen_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp)
        ) {
            NotesTopBar(
                timeLabel = uiState.timeLabel,
                dateLabel = uiState.dateLabel
            )
            Spacer(modifier = Modifier.height(24.dp))
            NotesHeader(onAddClick = { onNavigateToEditor(0L) })
            Spacer(modifier = Modifier.height(20.dp))
            NotesSearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange
            )
            Spacer(modifier = Modifier.height(20.dp))

            if (uiState.isEmpty) {
                NotesEmptyState(hasSearch = uiState.searchQuery.isNotBlank())
            } else {
                NotesLayout(
                    items = uiState.layoutItems,
                    onNoteClick = onNavigateToEditor,
                    onNoteDelete = { id, label -> viewModel.requestDelete(id, label) }
                )
            }
        }
    }

    NookDeleteDialog(
        pending = uiState.pendingDelete,
        onConfirm = viewModel::confirmDelete,
        onDismiss = viewModel::dismissDelete
    )
}

@Composable
private fun NotesTopBar(
    timeLabel: String,
    dateLabel: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = timeLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            color = Ink2
        )
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            color = Ink2
        )
    }
}

@Composable
private fun NotesHeader(onAddClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Notes",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = Lora,
                    fontWeight = FontWeight.Medium,
                    fontSize = 28.sp
                ),
                color = Ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "write your heart out",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DmSans,
                    fontSize = 13.sp
                ),
                color = Ink3
            )
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Mauve)
                .clickable(onClick = onAddClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add note",
                tint = Cream,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun NotesSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Cream2.copy(alpha = 0.92f))
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = Ink3,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "search your notes…",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = DmSans,
                        fontSize = 13.sp
                    ),
                    color = Ink3
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DmSans,
                    fontSize = 13.sp,
                    color = Ink
                ),
                singleLine = true,
                cursorBrush = SolidColor(Mauve)
            )
        }
    }
}

@Composable
private fun NotesEmptyState(hasSearch: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Cream2.copy(alpha = 0.88f))
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(
            text = if (hasSearch) {
                "no notes match that — try another word"
            } else {
                "nothing here yet — tap + and let it spill out"
            },
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = Lora,
                fontSize = 13.sp
            ),
            color = Ink2
        )
    }
}

@Composable
private fun NotesLayout(
    items: List<NoteLayoutItem>,
    onNoteClick: (Long) -> Unit,
    onNoteDelete: (Long, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach { item ->
            when (item) {
                is NoteLayoutItem.Wide -> {
                    WideNoteCard(
                        note = item.note,
                        onClick = { onNoteClick(item.note.id) },
                        onDelete = { onNoteDelete(item.note.id, item.note.title) }
                    )
                }
                is NoteLayoutItem.GridRow -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactNoteCard(
                            note = item.left,
                            onClick = { onNoteClick(item.left.id) },
                            onDelete = { onNoteDelete(item.left.id, item.left.title) },
                            modifier = Modifier.weight(1f)
                        )
                        if (item.right != null) {
                            CompactNoteCard(
                                note = item.right,
                                onClick = { onNoteClick(item.right.id) },
                                onDelete = { onNoteDelete(item.right.id, item.right.title) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WideNoteCard(
    note: NoteCardUi,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    NoteCardContainer(
        note = note,
        onClick = onClick,
        onDelete = onDelete,
        titleSize = 14.sp,
        bodySize = 13.sp,
        lineHeight = 22.sp,
        minHeight = 0.dp
    )
}

@Composable
private fun CompactNoteCard(
    note: NoteCardUi,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    NoteCardContainer(
        note = note,
        onClick = onClick,
        onDelete = onDelete,
        titleSize = 13.sp,
        bodySize = 12.sp,
        lineHeight = 20.sp,
        minHeight = 120.dp,
        modifier = modifier
    )
}

@Composable
private fun NoteCardContainer(
    note: NoteCardUi,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    titleSize: androidx.compose.ui.unit.TextUnit,
    bodySize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    minHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(note.colors.background.copy(alpha = 0.94f))
            .nookLongPressDelete(onClick = onClick, onDelete = onDelete)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = note.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = Lora,
                fontWeight = FontWeight.Medium,
                fontSize = titleSize
            ),
            color = note.colors.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (note.body.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = note.body,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = Lora,
                    fontSize = bodySize,
                    lineHeight = lineHeight,
                    fontStyle = if (note.useItalicBody) FontStyle.Italic else FontStyle.Normal
                ),
                color = note.colors.body,
                maxLines = if (note.isCompact) 4 else 6,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = note.dateLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = DmSans,
                fontSize = 10.sp
            ),
            color = note.colors.date
        )
    }
}
