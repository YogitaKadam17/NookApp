package com.nook.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nook.app.ui.components.NookDeleteDialog
import com.nook.app.ui.components.TaskCheckbox
import com.nook.app.ui.components.nookLongPressDelete
import com.nook.app.ui.navigation.Screen
import com.nook.app.ui.theme.Amber
import com.nook.app.ui.theme.AmberBg
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.Cream2
import com.nook.app.ui.theme.Cream3
import com.nook.app.ui.theme.DmSans
import com.nook.app.ui.theme.Ink
import com.nook.app.ui.theme.Ink2
import com.nook.app.ui.theme.Ink3
import com.nook.app.ui.theme.Lora
import com.nook.app.ui.theme.Pink
import com.nook.app.ui.theme.PinkBg
import com.nook.app.ui.theme.Terra

@Composable
fun HomeScreen(
    onNavigateTo: (Screen) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp)
    ) {
        HomeTopBar(
            timeLabel = uiState.timeLabel,
            dateLabel = uiState.dateLabel
        )
        Spacer(modifier = Modifier.height(28.dp))
        HomeGreeting(
            periodLabel = uiState.periodLabel,
            greeting = uiState.greeting
        )
        Spacer(modifier = Modifier.height(28.dp))
        SectionLabel(text = "today's thought")
        Spacer(modifier = Modifier.height(10.dp))
        TodaysThoughtCard(quote = uiState.thought)
        Spacer(modifier = Modifier.height(28.dp))
        SectionLabel(text = "your spaces")
        Spacer(modifier = Modifier.height(12.dp))
        YourSpacesGrid(
            spaces = uiState.spaces,
            onSpaceClick = onNavigateTo
        )
        Spacer(modifier = Modifier.height(28.dp))
        SectionLabel(text = "today")
        Spacer(modifier = Modifier.height(12.dp))
        TodaysTasks(
            tasks = uiState.tasks,
            onToggleTask = viewModel::toggleTask,
            onDeleteTask = { id, label -> viewModel.requestDelete(id, label) }
        )
    }

    NookDeleteDialog(
        pending = uiState.pendingDelete,
        onConfirm = viewModel::confirmDelete,
        onDismiss = viewModel::dismissDelete
    )
}

@Composable
private fun HomeTopBar(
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
            style = MaterialTheme.typography.labelMedium,
            color = Ink2
        )
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelMedium,
            color = Ink2
        )
    }
}

@Composable
private fun HomeGreeting(
    periodLabel: String,
    greeting: String
) {
    Column {
        Text(
            text = periodLabel,
            style = MaterialTheme.typography.labelMedium,
            color = Ink2
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = greeting,
            style = MaterialTheme.typography.displayLarge,
            color = Ink
        )
    }
}

@Composable
private fun SectionLabel(text: String) {

    val baseLetterSpacing =
        MaterialTheme.typography.labelSmall.letterSpacing

    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = DmSans,
            letterSpacing =
                if (baseLetterSpacing.isSpecified)
                    baseLetterSpacing * 1.4f
                else
                    1.sp
        ),
        color = Ink3
    )
}

@Composable
private fun TodaysThoughtCard(quote: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Cream2)
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Text(
            text = quote,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = Lora,
                fontStyle = FontStyle.Italic,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.15f
            ),
            color = Ink
        )
    }
}

@Composable
private fun YourSpacesGrid(
    spaces: List<HomeSpaceUi>,
    onSpaceClick: (Screen) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        spaces.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { space ->
                    SpaceTile(
                        space = space,
                        modifier = Modifier.weight(1f),
                        onClick = { onSpaceClick(space.destination) }
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SpaceTile(
    space: HomeSpaceUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .aspectRatio(1.05f)
            .clip(RoundedCornerShape(18.dp))
            .background(space.backgroundColor)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = space.emoji, style = MaterialTheme.typography.headlineMedium)
        Column {
            Text(
                text = space.title,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = Lora),
                color = space.accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = space.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = space.accentColor.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun TodaysTasks(
    tasks: List<HomeTaskUi>,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long, String) -> Unit
) {
    if (tasks.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Cream2)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = "nothing planned for today — enjoy the quiet",
                style = MaterialTheme.typography.bodyMedium,
                color = Ink2
            )
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tasks.forEach { task ->
            TaskRow(
                task = task,
                onToggle = { onToggleTask(task.id) },
                onDelete = { onDeleteTask(task.id, task.title) }
            )
        }
    }
}

@Composable
private fun TaskRow(
    task: HomeTaskUi,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Cream2)
            .nookLongPressDelete(onClick = onToggle, onDelete = onDelete)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TaskCheckbox(isCompleted = task.isCompleted)
        Text(
            text = task.title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (task.isCompleted) Ink3 else Ink,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        TaskTag(label = task.tag)
    }
}

@Composable
private fun TaskTag(label: String) {
    val (background, foreground) = when (label) {
        "read" -> AmberBg to Amber
        "write" -> PinkBg to Pink
        "health" -> Terra.copy(alpha = 0.12f) to Terra
        else -> Cream3.copy(alpha = 0.45f) to Ink2
    }

    Text(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        style = MaterialTheme.typography.labelSmall,
        color = foreground
    )
}
