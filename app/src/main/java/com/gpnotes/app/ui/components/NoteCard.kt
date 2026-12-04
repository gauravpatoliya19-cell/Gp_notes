package com.gpnotes.app.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gpnotes.app.data.model.Note
import java.text.SimpleDateFormat
import java.util.*

/**
 * Note Card representation in grid/list view.
 * Displays title, preview or lock placeholder, badges, category, and action trigger.
 */
@Composable
fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardColor = Color(note.color)
    val isLightCard = true
    val textColor = Color(0xFF1E293B)
    val subtitleColor = Color(0xFF475569)

    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateString = dateFormat.format(Date(note.updatedAt))

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Category & Pin & More button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Category Chip Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.08f),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Text(
                        text = note.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isPinned) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier
                                .size(18.dp)
                                .padding(end = 4.dp)
                        )
                    }

                    if (note.isLocked) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier
                                .size(18.dp)
                                .padding(end = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = onMoreClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = textColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Reminder Date Pill Badge (Dynamic: Overdue / Due Today / Upcoming)
            val reminderStatus = note.getReminderStatus()
            if (reminderStatus != com.gpnotes.app.data.model.ReminderStatus.NONE) {
                val reminderFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                val reminderText = note.reminderTimestamp?.let { reminderFormat.format(Date(it)) } ?: ""

                val (badgeBg, badgeTextCol, badgeIcon) = when (reminderStatus) {
                    com.gpnotes.app.data.model.ReminderStatus.OVERDUE ->
                        Triple(Color(0xFFFEE2E2), Color(0xFFDC2626), Icons.Default.ErrorOutline)
                    com.gpnotes.app.data.model.ReminderStatus.APPROACHING ->
                        Triple(Color(0xFFFEF3C7), Color(0xFFD97706), Icons.Default.HourglassTop)
                    com.gpnotes.app.data.model.ReminderStatus.COMPLETED ->
                        Triple(Color(0xFFDCFCE7), Color(0xFF15803D), Icons.Default.CheckCircle)
                    else ->
                        Triple(Color(0xFFE2E8F0), Color(0xFF475569), Icons.Default.Alarm)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = badgeTextCol,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (reminderStatus) {
                                com.gpnotes.app.data.model.ReminderStatus.OVERDUE -> "Overdue: $reminderText"
                                com.gpnotes.app.data.model.ReminderStatus.APPROACHING -> "Due Soon: $reminderText"
                                com.gpnotes.app.data.model.ReminderStatus.COMPLETED -> "Done"
                                else -> "Due: $reminderText"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = badgeTextCol
                        )
                    }
                }
            }

            // Title
            if (note.title.isNotBlank()) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Content preview (Hidden if locked for privacy)
            if (note.isLocked) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Encrypted Note (Locked)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFDC2626)
                    )
                }
            } else {
                Text(
                    text = if (note.content.isNotBlank()) note.content else "No content",
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer Date
            Text(
                text = dateString,
                style = MaterialTheme.typography.labelSmall,
                color = subtitleColor.copy(alpha = 0.8f)
            )
        }
    }
}
