package com.gpnotes.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gpnotes.app.data.model.Note
import java.text.SimpleDateFormat
import java.util.*

/**
 * Note Card matching Samsung Notes dark grid style from demo Image 3.
 * Shows content preview inside the card, and title + date below the card.
 */
@Composable
fun SamsungNotesGridCard(
    note: Note,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dayMonthFormat = SimpleDateFormat("d MMM", Locale.getDefault())
    val dateString = dayMonthFormat.format(Date(note.updatedAt))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Inner Card Box (Preview Container matching Image 3)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF202124)) // Dark Samsung Notes card color
                .padding(14.dp)
        ) {
            if (note.isLocked) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Encrypted Note",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFEF4444)
                    )
                }
            } else {
                Text(
                    text = if (note.content.isNotBlank()) note.content else note.title.ifBlank { "Empty note" },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    ),
                    color = Color(0xFFD1D5DB),
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Top-right corner indicators (Pin & Options)
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier
                            .size(16.dp)
                            .padding(end = 2.dp)
                    )
                }

                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Note Title Underneath (matching Image 3: e.g. "Text note 12/10")
        Text(
            text = if (note.title.isNotBlank()) note.title else "Text note",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Formatted Date Underneath & Dynamic Reminder Indicator
        val reminderStatus = note.getReminderStatus()
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (reminderStatus != com.gpnotes.app.data.model.ReminderStatus.NONE) {
                val (reminderTint, reminderLabel) = when (reminderStatus) {
                    com.gpnotes.app.data.model.ReminderStatus.OVERDUE -> Pair(Color(0xFFEF4444), "Overdue")
                    com.gpnotes.app.data.model.ReminderStatus.APPROACHING -> Pair(Color(0xFFF59E0B), "Due Today")
                    com.gpnotes.app.data.model.ReminderStatus.COMPLETED -> Pair(Color(0xFF10B981), "Done")
                    else -> Pair(Color(0xFF38BDF8), "Scheduled")
                }
                Icon(
                    imageVector = if (reminderStatus == com.gpnotes.app.data.model.ReminderStatus.OVERDUE) Icons.Default.Warning else Icons.Default.Alarm,
                    contentDescription = null,
                    tint = reminderTint,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "$reminderLabel • ",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = reminderTint
                )
            }

            Text(
                text = dateString,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
