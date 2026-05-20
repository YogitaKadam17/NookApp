package com.nook.app.ui.notes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.DmSans
import com.nook.app.ui.theme.Ink
import com.nook.app.ui.theme.Ink2
import com.nook.app.ui.theme.Ink3
import com.nook.app.ui.theme.Lora
import com.nook.app.ui.components.NookDeleteDialog
import com.nook.app.ui.components.PendingDelete
import com.nook.app.ui.theme.Mauve
import com.nook.app.ui.theme.Terra

@Composable
fun NoteEditorScreen(
    onNavigateBack: () -> Unit,
    viewModel: NoteEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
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
                CircularProgressIndicator(color = Mauve)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
            ) {
                NoteEditorTopBar(
                    isSaving = uiState.isSaving,
                    accent = uiState.colorStyle.title,
                    showDelete = uiState.noteId > 0L,
                    onBack = { viewModel.saveAndFinish(onNavigateBack) },
                    onSave = { viewModel.saveAndFinish(onNavigateBack) },
                    onDelete = { showDeleteConfirm = true }
                )
                Spacer(modifier = Modifier.height(16.dp))
                NoteEditorField(
                    value = uiState.title,
                    onValueChange = viewModel::onTitleChange,
                    placeholder = "title (optional)",
                    accent = uiState.colorStyle.title,
                    style = TextStyle(
                        fontFamily = Lora,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = Ink
                    )
                )
                Spacer(modifier = Modifier.height(14.dp))
                NoteEditorField(
                    value = uiState.content,
                    onValueChange = viewModel::onContentChange,
                    placeholder = "write your heart out…",
                    accent = uiState.colorStyle.title,
                    style = TextStyle(
                        fontFamily = Lora,
                        fontSize = 18.sp,
                        lineHeight = 30.sp,
                        color = Ink
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 280.dp),
                    singleLine = false
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        NookDeleteDialog(
            pending = if (showDeleteConfirm) {
                PendingDelete(id = uiState.noteId, label = "this note")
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
private fun NoteEditorTopBar(
    isSaving: Boolean,
    accent: androidx.compose.ui.graphics.Color,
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
                    color = accent,
                    strokeWidth = 2.dp
                )
            } else {
                TextButton(onClick = onSave) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = accent,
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
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteEditorField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    accent: androidx.compose.ui.graphics.Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Cream.copy(alpha = 0.42f))
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = style,
            singleLine = singleLine,
            cursorBrush = SolidColor(accent),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = style.copy(
                            color = Ink3,
                            fontStyle = FontStyle.Italic
                        )
                    )
                }
                inner()
            }
        )
    }
}
