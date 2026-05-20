package com.nook.app.ui.keeps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nook.app.ui.components.NookDeleteDialog
import com.nook.app.ui.components.nookLongPressDelete
import com.nook.app.ui.theme.Amber
import com.nook.app.ui.theme.AmberBg
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.Cream2
import com.nook.app.ui.theme.DmSans
import com.nook.app.ui.theme.Ink
import com.nook.app.ui.theme.Ink2
import com.nook.app.ui.theme.Ink3
import com.nook.app.ui.theme.Lora
import com.nook.app.ui.theme.Pink

@Composable
fun KeepsScreen(
    onNavigateToEditor: (keepId: Long) -> Unit,
    viewModel: KeepsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshClipboard()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp)
    ) {
        KeepsTopBar(
            timeLabel = uiState.timeLabel,
            dateLabel = uiState.dateLabel
        )
        Spacer(modifier = Modifier.height(24.dp))
        KeepsHeader(onAddClick = { onNavigateToEditor(0L) })
        Spacer(modifier = Modifier.height(20.dp))
        KeepsSearchBar(
            query = uiState.searchQuery,
            onQueryChange = viewModel::onSearchQueryChange
        )
        Spacer(modifier = Modifier.height(14.dp))
        KeepFilterPills(
            selected = uiState.filter,
            onSelected = viewModel::onFilterSelected
        )
        Spacer(modifier = Modifier.height(16.dp))

        uiState.clipboardClip?.let { clip ->
            PasteFromClipboardCard(
                clip = clip,
                onSave = viewModel::saveFromClipboard
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (uiState.isEmpty) {
            KeepsEmptyState(
                hasSearch = uiState.searchQuery.isNotBlank(),
                isUnreadFilter = uiState.filter == KeepFilter.UNREAD
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.keeps.forEach { keep ->
                    KeepCard(
                        keep = keep,
                        onClick = { onNavigateToEditor(keep.id) },
                        onDelete = {
                            viewModel.requestDelete(keep.id, keep.title)
                        }
                    )
                }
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
private fun KeepsTopBar(timeLabel: String, dateLabel: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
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
private fun KeepsHeader(onAddClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Keeps",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = Lora,
                    fontWeight = FontWeight.Medium,
                    fontSize = 28.sp
                ),
                color = Ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "links, notes, anything for later",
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
                .background(Amber)
                .clickable(onClick = onAddClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add keep",
                tint = Cream,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun KeepsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Cream2)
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
                    text = "search your keeps…",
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
                cursorBrush = SolidColor(Amber)
            )
        }
    }
}

@Composable
private fun KeepFilterPills(
    selected: KeepFilter,
    onSelected: (KeepFilter) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        KeepFilterPill(
            label = "all",
            selected = selected == KeepFilter.ALL,
            onClick = { onSelected(KeepFilter.ALL) }
        )
        KeepFilterPill(
            label = "unread",
            selected = selected == KeepFilter.UNREAD,
            onClick = { onSelected(KeepFilter.UNREAD) }
        )
    }
}

@Composable
private fun KeepFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Amber else Cream2)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = DmSans,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = if (selected) Cream else Ink2
        )
    }
}

@Composable
private fun PasteFromClipboardCard(
    clip: ClipboardClip,
    onSave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AmberBg)
            .clickable(onClick = onSave)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.ContentPaste,
            contentDescription = null,
            tint = Amber,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (clip.isUrl) "paste link from clipboard" else "paste from clipboard",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                ),
                color = Amber
            )
            Text(
                text = clip.text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSans,
                    fontSize = 11.sp
                ),
                color = Ink3,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "save",
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Amber)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = DmSans,
                fontSize = 12.sp
            ),
            color = Cream
        )
    }
}

@Composable
private fun KeepCard(
    keep: KeepCardUi,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(keep.colors.background)
            .nookLongPressDelete(onClick = onClick, onDelete = onDelete)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(keep.colors.title.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = keep.cardInitial,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = Lora,
                    fontWeight = FontWeight.Medium
                ),
                color = keep.colors.title
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = keep.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = Lora,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    ),
                    color = keep.colors.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (keep.isUnread) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Pink)
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = keep.sourceLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSans,
                    fontSize = 11.sp
                ),
                color = keep.colors.date
            )
            if (!keep.preview.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = keep.preview,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = DmSans,
                        fontSize = 12.sp
                    ),
                    color = keep.colors.body,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = keep.dateLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSans,
                    fontSize = 10.sp
                ),
                color = keep.colors.date
            )
        }
    }
}

@Composable
private fun KeepsEmptyState(
    hasSearch: Boolean,
    isUnreadFilter: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Cream2)
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(
            text = when {
                hasSearch -> "no keeps match that"
                isUnreadFilter -> "you're all caught up"
                else -> "save a link, a quote, or anything you want to come back to"
            },
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = Lora,
                fontSize = 13.sp
            ),
            color = Ink2
        )
    }
}
