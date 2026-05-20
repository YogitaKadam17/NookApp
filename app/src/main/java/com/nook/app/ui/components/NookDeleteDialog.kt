package com.nook.app.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.nook.app.ui.theme.Cream
import com.nook.app.ui.theme.DmSans
import com.nook.app.ui.theme.Ink
import com.nook.app.ui.theme.Ink2
import com.nook.app.ui.theme.Lora
import com.nook.app.ui.theme.Terra

data class PendingDelete(
    val id: Long,
    val label: String
)

@Composable
fun NookDeleteDialog(
    pending: PendingDelete?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (pending == null) return

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        title = {
            Text(
                text = "delete this?",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = Lora),
                color = Ink
            )
        },
        text = {
            Text(
                text = "“${pending.label}” will be removed.",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DmSans),
                color = Ink2
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("delete", color = Terra)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("cancel", color = Ink2)
            }
        }
    )
}
