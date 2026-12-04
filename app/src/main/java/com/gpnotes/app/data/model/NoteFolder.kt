package com.gpnotes.app.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Folder model matching the demo visual styles (Image 1 & 2).
 */
data class NoteFolder(
    val name: String,
    val iconType: String,
    val colorHex: Long,
    val isLocked: Boolean = false
) {
    fun getIcon(): ImageVector {
        return when (iconType) {
            "STAR" -> Icons.Default.Star
            "WORK" -> Icons.Default.Work
            "FACE" -> Icons.Default.Face
            "FOOD" -> Icons.Default.Restaurant
            "SHOPPING" -> Icons.Default.ShoppingBag
            "BOOK" -> Icons.Default.MenuBook
            "KEY" -> Icons.Default.VpnKey
            else -> Icons.Default.Folder
        }
    }

    companion object {
        val DefaultFolders = listOf(
            NoteFolder("IMPORTANT", "STAR", 0xFFFFCDD2),
            NoteFolder("Work Notes", "WORK", 0xFFFFE0B2),
            NoteFolder("Kids Stuff", "FACE", 0xFFFFF9C4),
            NoteFolder("Recipes", "FOOD", 0xFFFFF59D),
            NoteFolder("Shopping List", "SHOPPING", 0xFFC8E6C9),
            NoteFolder("To Read", "BOOK", 0xFFE1BEE7),
            NoteFolder("Password Hints", "KEY", 0xFFE0E0E0, isLocked = true),
            NoteFolder("Misc", "FOLDER", 0xFFFFFFFF)
        )
    }
}
