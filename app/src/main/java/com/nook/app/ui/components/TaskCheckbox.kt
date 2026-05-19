package com.nook.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.Ink3
import com.nook.app.ui.theme.Terra

@Composable
fun TaskCheckbox(
    isCompleted: Boolean,
    modifier: Modifier = Modifier
) {
    if (isCompleted) {
        Box(
            modifier = modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Terra),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Cream,
                modifier = Modifier.size(14.dp)
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(width = 1.5.dp, color = Ink3, shape = CircleShape)
                .background(Cream)
        )
    }
}
