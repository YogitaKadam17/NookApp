package com.nook.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.nookLongPressDelete(
    onClick: () -> Unit,
    onDelete: () -> Unit
): Modifier = this.combinedClickable(
    onClick = onClick,
    onLongClick = onDelete
)
