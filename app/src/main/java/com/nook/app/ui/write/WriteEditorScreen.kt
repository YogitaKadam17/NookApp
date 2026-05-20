package com.nook.app.ui.write

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nook.app.R
import com.nook.app.domain.model.DiaryEntryType
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.DmSans
import com.nook.app.ui.theme.Ink
import com.nook.app.ui.theme.Ink2
import com.nook.app.ui.theme.Ink3
import com.nook.app.ui.theme.Lora
import com.nook.app.ui.components.NookDeleteDialog
import com.nook.app.ui.components.PendingDelete
import com.nook.app.ui.theme.Pink
import com.nook.app.ui.theme.Terra

@Composable
fun WriteEditorScreen(
    onNavigateBack: () -> Unit,
    viewModel: WriteEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    BackHandler {
        viewModel.saveAndFinish(onNavigateBack)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.write_editor_screen_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Pink)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
            ) {
                EditorTopBar(
                    isSaving = uiState.isSaving,
                    showDelete = uiState.entryId > 0L,
                    onBack = { viewModel.saveAndFinish(onNavigateBack) },
                    onSave = { viewModel.saveAndFinish(onNavigateBack) },
                    onDelete = { showDeleteConfirm = true }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.dateLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = DmSans,
                        fontSize = 12.sp
                    ),
                    color = Ink2
                )
                Spacer(modifier = Modifier.height(14.dp))
                EditorTypeChips(
                    chips = uiState.typeChips,
                    selectedType = uiState.type,
                    onTypeSelected = viewModel::onTypeSelected
                )
                Spacer(modifier = Modifier.height(16.dp))
                EditorTextArea(
                    content = uiState.content,
                    onContentChange = viewModel::onContentChange,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        NookDeleteDialog(
            pending = if (showDeleteConfirm) {
                PendingDelete(id = uiState.entryId, label = "this entry")
            } else {
                null
            },
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteAndFinish(onNavigateBack)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun EditorTopBar(
    isSaving: Boolean,
    showDelete: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Ink
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showDelete && !isSaving) {
                TextButton(onClick = onDelete) {
                    Text(
                        text = "delete",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSans,
                            fontSize = 14.sp
                        ),
                        color = Terra
                    )
                }
            }
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Pink,
                    strokeWidth = 2.dp
                )
            } else {
                TextButton(onClick = onSave) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Pink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "save",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DmSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            ),
                            color = Pink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorTypeChips(
    chips: List<EditorTypeChipUi>,
    selectedType: DiaryEntryType,
    onTypeSelected: (DiaryEntryType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        chips.forEach { chip ->
            val selected = chip.type == selectedType
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        chip.backgroundColor.copy(alpha = if (selected) 0.95f else 0.72f)
                    )
                    .clickable { onTypeSelected(chip.type) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = chip.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = DmSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = chip.foregroundColor
                )
            }
        }
    }
}

@Composable
private fun EditorTextArea(
    content: String,
    onContentChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Cream.copy(alpha = 0.42f))
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        BasicTextField(
            value = content,
            onValueChange = onContentChange,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            textStyle = TextStyle(
                fontFamily = Lora,
                fontSize = 18.sp,
                lineHeight = 28.sp,
                color = Ink
            ),
            cursorBrush = SolidColor(Pink),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxSize()) {
                    if (content.isEmpty()) {
                        Text(
                            text = "begin writing…",
                            style = TextStyle(
                                fontFamily = Lora,
                                fontSize = 18.sp,
                                lineHeight = 28.sp,
                                fontStyle = FontStyle.Italic,
                                color = Ink3
                            )
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}
