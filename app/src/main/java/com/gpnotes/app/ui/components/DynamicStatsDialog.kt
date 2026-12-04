package com.gpnotes.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.gpnotes.app.data.model.Note
import java.text.SimpleDateFormat
import java.util.*

/**
 * Dynamic Pop Dialog displaying detailed Note Statistics & Metadata.
 */
@Composable
fun DynamicStatsDialog(
    note: Note,
    isOpen: Boolean,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val words = if (note.content.isBlank()) 0 else note.content.trim().split("\\s+".toRegex()).size
    val chars = note.content.length
    val lines = if (note.content.isBlank()) 0 else note.content.lines().size
    val readMinutes = maxOf(1, words / 200)

    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val createdStr = dateFormat.format(Date(note.createdAt))
    val modifiedStr = dateFormat.format(Date(note.updatedAt))

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Stats",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Note Statistics",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                StatRow("Words", "$words words")
                StatRow("Characters", "$chars chars")
                StatRow("Lines", "$lines lines")
                StatRow("Reading Time", "~$readMinutes min")
                Divider(modifier = Modifier.padding(vertical = 10.dp))
                StatRow("Category", note.category)
                StatRow("Created", createdStr)
                StatRow("Last Modified", modifiedStr)
                StatRow("Encrypted", if (note.isLocked) "Yes (AES-256 GCM)" else "No")

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
