package com.nook.app.ui.write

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nook.app.domain.model.DiaryEntryType
import com.nook.app.ui.components.NookDeleteDialog
import com.nook.app.ui.components.nookLongPressDelete
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.Cream2
import com.nook.app.ui.theme.DmSans
import com.nook.app.ui.theme.Ink
import com.nook.app.ui.theme.Ink2
import com.nook.app.ui.theme.Ink3
import com.nook.app.ui.theme.Lora
import com.nook.app.ui.theme.Pink
import com.nook.app.ui.theme.TerraBg

@Composable
fun WriteScreen(
    onNavigateToEditor: (entryId: Long, type: DiaryEntryType?) -> Unit,
    viewModel: WriteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 28.dp)
    ) {
        WriteTopBar(
            timeLabel = uiState.timeLabel,
            dateLabel = uiState.dateLabel
        )
        Spacer(modifier = Modifier.height(24.dp))
        WriteHeader(subtitle = uiState.subtitle)
        Spacer(modifier = Modifier.height(20.dp))
        WriteTypeTabs(
            tabs = uiState.tabs,
            selectedFilter = uiState.selectedFilter,
            onTabSelected = viewModel::onTabSelected
        )
        Spacer(modifier = Modifier.height(20.dp))
        TodaysNudgeCard(prompt = uiState.nudge)
        Spacer(modifier = Modifier.height(24.dp))
        WriteSectionLabel(text = "recent entries")
        Spacer(modifier = Modifier.height(12.dp))
        RecentEntries(
            entries = uiState.entries,
            onEntryClick = { entryId -> onNavigateToEditor(entryId, null) },
            onEntryDelete = { id, label -> viewModel.requestDelete(id, label) }
        )
        Spacer(modifier = Modifier.height(24.dp))
        StartEntryButton(
            onClick = { onNavigateToEditor(0L, uiState.selectedFilter) }
        )
    }

    NookDeleteDialog(
        pending = uiState.pendingDelete,
        onConfirm = viewModel::confirmDelete,
        onDismiss = viewModel::dismissDelete
    )
}

@Composable
private fun WriteTopBar(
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
private fun WriteHeader(subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Write",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = Lora,
                    fontWeight = FontWeight.Medium,
                    fontSize = 28.sp
                ),
                color = Ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DmSans,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = Ink2
            )
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Cream2)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = Ink3,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun WriteTypeTabs(
    tabs: List<WriteTypeTabUi>,
    selectedFilter: DiaryEntryType?,
    onTabSelected: (DiaryEntryType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        tabs.forEach { tab ->
            val selected = selectedFilter == tab.type
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        tab.backgroundColor.copy(alpha = if (selected) 1f else 0.72f)
                    )
                    .clickable { onTabSelected(tab.type) }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = DmSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = tab.foregroundColor
                )
            }
        }
    }
}

@Composable
private fun TodaysNudgeCard(prompt: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TerraBg)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "today's nudge",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = DmSans,
                fontSize = 10.sp,
                letterSpacing = 1.2.sp
            ),
            color = Ink2
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = prompt,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = Lora,
                fontStyle = FontStyle.Italic,
                fontSize = 13.sp,
                lineHeight = 20.sp
            ),
            color = Ink
        )
    }
}

@Composable
private fun WriteSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = DmSans,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp
        ),
        color = Ink3
    )
}

@Composable
private fun RecentEntries(
    entries: List<WriteEntryUi>,
    onEntryClick: (Long) -> Unit,
    onEntryDelete: (Long, String) -> Unit
) {
    if (entries.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Cream2)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = "no entries yet — your first page is waiting",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = Lora,
                    fontSize = 13.sp
                ),
                color = Ink2
            )
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        entries.forEach { entry ->
            EntryCard(
                entry = entry,
                onClick = { onEntryClick(entry.id) },
                onDelete = { onEntryDelete(entry.id, entry.preview.take(40)) }
            )
        }
    }
}

@Composable
private fun EntryCard(
    entry: WriteEntryUi,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Cream2)
            .nookLongPressDelete(onClick = onClick, onDelete = onDelete)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.dateTimeLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSans,
                    fontSize = 10.sp
                ),
                color = Ink3
            )
            Text(
                text = entry.typeLabel,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(entry.chipBackground)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSans,
                    fontSize = 10.sp
                ),
                color = entry.chipForeground
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = entry.preview,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = Lora,
                fontSize = 13.sp,
                lineHeight = 19.sp
            ),
            color = Ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StartEntryButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Pink,
            contentColor = Cream
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = "start today's entry",
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = DmSans,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        )
    }
}
