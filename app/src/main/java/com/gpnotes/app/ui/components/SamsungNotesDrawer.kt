package com.gpnotes.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gpnotes.app.data.model.Note
import com.gpnotes.app.data.model.NoteFolder

/**
 * Samsung Notes Navigation Drawer matching Image 2 demo.
 */
@Composable
fun SamsungNotesDrawer(
    totalNotesCount: Int,
    trashCount: Int,
    folders: List<NoteFolder>,
    allNotes: List<Note>,
    selectedFolder: String,
    onSelectAllNotes: () -> Unit,
    onSelectTrash: () -> Unit,
    onSelectSecurity: () -> Unit,
    onSelectFolder: (String) -> Unit,
    onManageFolders: () -> Unit,
    onClearAllData: () -> Unit = {},
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(310.dp),
        drawerContainerColor = Color(0xFF1E1F22),
        drawerContentColor = Color(0xFFE2E8F0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp, horizontal = 12.dp)
        ) {
            // Header with Settings and Orange Alert Dot (Image 2)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    IconButton(onClick = {
                        onSelectSecurity()
                        onCloseDrawer()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color(0xFFCBD5E1)
                        )
                    }
                    // Orange Notification Dot matching Image 2
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF7043))
                            .align(Alignment.TopEnd)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // "All notes" Item
            DrawerRowItem(
                icon = Icons.Default.Description,
                title = "All notes",
                count = totalNotesCount,
                isSelected = selectedFolder == "All",
                onClick = {
                    onSelectAllNotes()
                    onCloseDrawer()
                }
            )

            // "Shared notes" Item with BETA Badge matching Image 2
            DrawerRowItem(
                icon = Icons.Default.Group,
                title = "Shared notes",
                badgeText = "BETA",
                isSelected = false,
                onClick = { onCloseDrawer() }
            )

            // "Recycle bin" Item
            DrawerRowItem(
                icon = Icons.Default.DeleteOutline,
                title = "Recycle bin",
                count = trashCount,
                isSelected = false,
                onClick = {
                    onSelectTrash()
                    onCloseDrawer()
                }
            )

            // "Set Password & Fingerprint" Item
            DrawerRowItem(
                icon = Icons.Default.VpnKey,
                title = "Set Password & Fingerprint",
                badgeText = "SECURITY",
                isSelected = false,
                onClick = {
                    onSelectSecurity()
                    onCloseDrawer()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Divider(
                color = Color(0xFF334155).copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // "Folders" Header with Count (Image 2)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Folders",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Folders",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFE2E8F0)
                    )
                }

                Text(
                    text = "${folders.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }

            // List of Folders
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(folders) { folder ->
                    val folderCount = allNotes.count {
                        it.category.equals(folder.name, ignoreCase = true)
                    }
                    DrawerRowItem(
                        icon = folder.getIcon(),
                        title = folder.name,
                        count = folderCount,
                        isSelected = selectedFolder.equals(folder.name, ignoreCase = true),
                        onClick = {
                            onSelectFolder(folder.name)
                            onCloseDrawer()
                        }
                    )
                }
            }

            // "Clear All Data" row
            DrawerRowItem(
                icon = Icons.Default.DeleteForever,
                title = "Clear All Data",
                isSelected = false,
                onClick = {
                    onCloseDrawer()
                    onClearAllData()
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // "Manage folders" Pill Button matching Image 2
            Button(
                onClick = {
                    onManageFolders()
                    onCloseDrawer()
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2A2B2F),
                    contentColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = "Manage folders",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                )
            }
        }
    }
}

@Composable
private fun DrawerRowItem(
    icon: ImageVector,
    title: String,
    count: Int? = null,
    badgeText: String? = null,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFF323438) else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) Color(0xFFFFFFFF) else Color(0xFFCBD5E1),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (isSelected) Color(0xFFFFFFFF) else Color(0xFFCBD5E1)
                )

                if (badgeText != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFF475569)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFE2E8F0),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            if (count != null) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}
