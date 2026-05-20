package com.nook.app.ui.todo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nook.app.domain.model.TaskSection
import com.nook.app.ui.components.NookDeleteDialog
import com.nook.app.ui.components.TaskCheckbox
import com.nook.app.ui.components.nookLongPressDelete
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.Cream2
import com.nook.app.ui.theme.DmSans
import com.nook.app.ui.theme.Ink
import com.nook.app.ui.theme.Ink2
import com.nook.app.ui.theme.Ink3
import com.nook.app.ui.theme.Lora
import com.nook.app.ui.theme.Pink
import com.nook.app.ui.theme.PinkBg
import com.nook.app.ui.theme.Terra
import java.time.LocalDate
import kotlinx.coroutines.delay

@Composable
fun DoScreen(
    viewModel: DoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp)
        ) {
            DoHeader(
                dateLabel = uiState.headerDateLabel,
                onAddClick = viewModel::openAddDialog
            )
            Spacer(modifier = Modifier.height(20.dp))
            DateStrip(
                days = uiState.dayStrip,
                onDaySelected = viewModel::selectDate
            )
            Spacer(modifier = Modifier.height(24.dp))
            DoTaskContent(
                sections = uiState.sections,
                flatTasks = uiState.flatTasks,
                onToggleTask = viewModel::toggleTask,
                onDeleteTask = { id, label -> viewModel.requestDelete(id, label) }
            )
        }

        NookDeleteDialog(
            pending = uiState.pendingDelete,
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::dismissDelete
        )

        if (uiState.showAddDialog) {
            AddTaskDialog(
                onDismiss = viewModel::dismissAddDialog,
                onAdd = viewModel::addTask
            )
        }
    }
}

@Composable
private fun DoHeader(
    dateLabel: String,
    onAddClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Do",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = Lora,
                    fontWeight = FontWeight.Medium,
                    fontSize = 28.sp
                ),
                color = Ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = dateLabel,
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
                .background(Terra)
                .clickable(onClick = onAddClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add task",
                tint = Cream,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DateStrip(
    days: List<DoDayUi>,
    onDaySelected: (LocalDate) -> Unit
) {
    val todayIndex = remember(days) { days.indexOfFirst { it.isToday }.coerceAtLeast(0) }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (todayIndex - 3).coerceAtLeast(0)
    )
    val density = LocalDensity.current

    LaunchedEffect(days) {
        if (days.isEmpty()) return@LaunchedEffect
        val index = days.indexOfFirst { it.isToday }
        if (index < 0) return@LaunchedEffect

        var attempts = 0
        while (listState.layoutInfo.viewportSize.width == 0 && attempts < 30) {
            delay(16)
            attempts++
        }

        val viewportWidth = listState.layoutInfo.viewportSize.width
        if (viewportWidth == 0) {
            listState.scrollToItem(index)
            return@LaunchedEffect
        }

        val itemWidthPx = with(density) { 52.dp.roundToPx() }
        val centerOffset = -(viewportWidth / 2 - itemWidthPx / 2)
        listState.animateScrollToItem(index, scrollOffset = centerOffset)
    }

    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(
            count = days.size,
            key = { days[it].date.toString() }
        ) { index ->
            val day = days[index]
            val selected = day.isSelected
            Column(
                modifier = Modifier
                    .width(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) Pink else Cream2)
                    .clickable { onDaySelected(day.date) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = day.dayNumber,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = DmSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = if (selected) PinkBg else Ink
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = day.dayLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = DmSans,
                        fontSize = 9.sp
                    ),
                    color = if (selected) PinkBg.copy(alpha = 0.9f) else Ink3
                )
            }
        }
    }
}

@Composable
private fun DoTaskContent(
    sections: List<DoTaskSectionUi>,
    flatTasks: List<DoTaskUi>,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long, String) -> Unit
) {
    if (sections.isEmpty() && flatTasks.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Cream2)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = "nothing here yet — tap + to add something gentle",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DmSans,
                    fontSize = 13.sp
                ),
                color = Ink2
            )
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        sections.forEach { section ->
            DoTaskSection(
                label = section.label,
                tasks = section.tasks,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask
            )
        }
        if (flatTasks.isNotEmpty() && sections.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                flatTasks.forEach { task ->
                    DoTaskRow(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onDelete = { onDeleteTask(task.id, task.title) }
                    )
                }
            }
        } else if (flatTasks.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                flatTasks.forEach { task ->
                    DoTaskRow(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onDelete = { onDeleteTask(task.id, task.title) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DoTaskSection(
    label: String,
    tasks: List<DoTaskUi>,
    onToggleTask: (Long) -> Unit,
    onDeleteTask: (Long, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DoSectionLabel(text = label)
        tasks.forEach { task ->
            DoTaskRow(
                task = task,
                onToggle = { onToggleTask(task.id) },
                onDelete = { onDeleteTask(task.id, task.title) }
            )
        }
    }
}

@Composable
private fun DoSectionLabel(text: String) {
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
private fun DoTaskRow(
    task: DoTaskUi,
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
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = DmSans,
                fontSize = 13.sp
            ),
            color = if (task.isCompleted) Ink3 else Ink,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (!task.timeLabel.isNullOrBlank()) {
            Text(
                text = task.timeLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DmSans,
                    fontSize = 11.sp
                ),
                color = Ink3
            )
        }
    }
}

@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, TaskSection) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var section by remember { mutableStateOf(TaskSection.MORNING) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        title = {
            Text(
                text = "new task",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = Lora),
                color = Ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                NookDialogField(
                    value = title,
                    onValueChange = { title = it },
                    label = "what needs doing?"
                )
                NookDialogField(
                    value = time,
                    onValueChange = { time = it },
                    label = "time (optional, e.g. 7:00 am)"
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskSection.entries.forEach { option ->
                        val selected = section == option
                        val label = TaskFormatting.sectionLabel(option) ?: "anytime"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) PinkBg else Cream2)
                                .clickable { section = option }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSans),
                                color = if (selected) Pink else Ink2
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(title, time, section) },
                enabled = title.isNotBlank()
            ) {
                Text("add", color = Pink)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("cancel", color = Ink2)
            }
        }
    )
}

@Composable
private fun NookDialogField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = DmSans)
            )
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = DmSans,
            fontSize = 14.sp
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Pink,
            unfocusedBorderColor = Ink3,
            focusedLabelColor = Pink,
            unfocusedLabelColor = Ink2,
            cursorColor = Pink,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink
        ),
        shape = RoundedCornerShape(12.dp)
    )
}
