package com.gpnotes.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.gpnotes.app.data.model.Note
import com.gpnotes.app.ui.theme.NoteCardColors

/**
 * Dynamic Action Pop Menu for quick operations on a note.
 */
@Composable
fun DynamicActionMenuDialog(
    note: Note,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleLock: () -> Unit,
    onSelectColor: (Long) -> Unit,
    onSetReminder: () -> Unit,
    onShowStats: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = if (note.title.isNotBlank()) note.title else "Quick Actions",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Color Picker Row
                Text(
                    text = "Note Color",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(NoteCardColors) { color ->
                        val isSelected = note.color == color.toArgb().toLong()
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    onSelectColor(color.toArgb().toLong())
                                    onDismiss()
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                // Action Items
                ActionMenuItem(
                    icon = if (note.isPinned) Icons.Default.PushPin else Icons.Default.PinInvoke,
                    title = if (note.isPinned) "Unpin Note" else "Pin to Top",
                    onClick = {
                        onTogglePin()
                        onDismiss()
                    }
                )

                ActionMenuItem(
                    icon = if (note.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                    title = if (note.isLocked) "Unlock / Remove Security" else "Lock with Biometric & PIN",
                    onClick = {
                        onToggleLock()
                        onDismiss()
                    }
                )

                ActionMenuItem(
                    icon = Icons.Default.Alarm,
                    title = if (note.reminderTimestamp != null) "Change / Remove Reminder" else "Set Date Reminder / Due Date",
                    onClick = {
                        onSetReminder()
                        onDismiss()
                    }
                )

                ActionMenuItem(
                    icon = Icons.Default.Analytics,
                    title = "Note Information & Stats",
                    onClick = {
                        onShowStats()
                        onDismiss()
                    }
                )

                ActionMenuItem(
                    icon = Icons.Default.Share,
                    title = "Share Note",
                    onClick = {
                        onShare()
                        onDismiss()
                    }
                )

                ActionMenuItem(
                    icon = Icons.Default.DeleteOutline,
                    title = "Move to Trash",
                    iconColor = MaterialTheme.colorScheme.error,
                    textColor = MaterialTheme.colorScheme.error,
                    onClick = {
                        onDelete()
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun ActionMenuItem(
    icon: ImageVector,
    title: String,
    iconColor: Color = MaterialTheme.colorScheme.onSurface,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor
        )
    }
}
