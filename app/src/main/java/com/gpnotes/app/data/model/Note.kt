package com.gpnotes.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a Note in GP_notes.
 * Contains metadata for security, categorization, pinning, colors, and dynamic date reminders.
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val category: String = "General",
    val color: Long = 0xFFFFFFFF,
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val isEncrypted: Boolean = false,
    val isTrash: Boolean = false,
    val reminderTimestamp: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Helper to classify reminder timing:
     * - OVERDUE: date has passed ("vy jay toy")
     * - APPROACHING: date is near / today ("paasse aave")
     * - UPCOMING: future date
     * - NONE / COMPLETED
     */
    fun getReminderStatus(currentTime: Long = System.currentTimeMillis()): ReminderStatus {
        val reminder = reminderTimestamp ?: return ReminderStatus.NONE
        if (isCompleted) return ReminderStatus.COMPLETED
        val diff = reminder - currentTime
        return when {
            diff < 0 -> ReminderStatus.OVERDUE
            diff in 0..(24 * 3600 * 1000) -> ReminderStatus.APPROACHING
            else -> ReminderStatus.UPCOMING
        }
    }
}

enum class ReminderStatus {
    NONE,
    APPROACHING, // "date paasse aave"
    OVERDUE,     // "date vy jay toy"
    UPCOMING,
    COMPLETED
}
