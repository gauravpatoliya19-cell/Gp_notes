package com.gpnotes.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gpnotes.app.data.model.Note
import com.gpnotes.app.data.model.NoteFolder
import com.gpnotes.app.ui.components.*
import com.gpnotes.app.ui.viewmodel.NotesViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class ViewDisplayMode {
    GRID,       // Samsung Notes 2-column dark grid (Image 3)
    FOLDERS     // ColorNote folder tabs & styles (Image 1)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NotesHomeScreen(
    viewModel: NotesViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onNavigateToTrash: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onAuthenticateNote: (Note, onSuccess: () -> Unit) -> Unit,
    onShareNote: (Note) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val notes by viewModel.activeNotes.collectAsState()
    val trashNotes by viewModel.trashNotes.collectAsState()
    val overdueNotes by viewModel.overdueNotes.collectAsState()
    val approachingNotes by viewModel.approachingNotes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val popState by viewModel.popDialogState.collectAsState()

    var viewMode by remember { mutableStateOf(ViewDisplayMode.GRID) }
    var isSearchActive by remember { mutableStateOf(false) }

    // Dynamic Folders list
    var foldersList by remember { mutableStateOf(NoteFolder.DefaultFolders) }
    var isFolderDialogOpen by remember { mutableStateOf(false) }

    var selectedNoteForAction by remember { mutableStateOf<Note?>(null) }
    var selectedNoteForStats by remember { mutableStateOf<Note?>(null) }
    var selectedNoteForReminder by remember { mutableStateOf<Note?>(null) }

    // Grouping notes by month/sections (like Image 3)
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val pinnedNotes = remember(notes) { notes.filter { it.isPinned } }
    val unpinnedNotes = remember(notes) { notes.filter { !it.isPinned } }

    val notesByMonth = remember(unpinnedNotes) {
        unpinnedNotes.groupBy { note ->
            monthFormat.format(Date(note.updatedAt))
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SamsungNotesDrawer(
                totalNotesCount = notes.size,
                trashCount = trashNotes.size,
                folders = foldersList,
                allNotes = notes,
                selectedFolder = selectedCategory,
                onSelectAllNotes = { viewModel.setSelectedCategory("All") },
                onSelectTrash = onNavigateToTrash,
                onSelectSecurity = onNavigateToSecurity,
                onSelectFolder = { folderName -> viewModel.setSelectedCategory(folderName) },
                onManageFolders = { isFolderDialogOpen = true },
                onClearAllData = { viewModel.confirmClearAllNotes() },
                onCloseDrawer = { coroutineScope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        if (isSearchActive) {
                            TextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                placeholder = { Text("Search notes...") },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (selectedCategory == "All") "GP_notes" else selectedCategory,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${notes.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        // Hamburger Menu Icon with Orange/Red Dot (Image 3)
                        Box(modifier = Modifier.padding(start = 4.dp)) {
                            IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Open Drawer"
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF5722))
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-8).dp, y = 8.dp)
                            )
                        }
                    },
                    actions = {
                        // Dynamic Reminder Bell with Badged Alert Count ("paasse aave" / "vy jay toy")
                        val totalDueCount = overdueNotes.size + approachingNotes.size
                        IconButton(onClick = { viewModel.openDueNotesDialog() }) {
                            BadgedBox(
                                badge = {
                                    if (totalDueCount > 0) {
                                        Badge(
                                            containerColor = if (overdueNotes.isNotEmpty()) Color(0xFFDC2626) else Color(0xFFD97706)
                                        ) {
                                            Text("$totalDueCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (overdueNotes.isNotEmpty()) Icons.Default.NotificationImportant else Icons.Default.Notifications,
                                    contentDescription = "Due & Overdue Reminders",
                                    tint = if (overdueNotes.isNotEmpty()) Color(0xFFDC2626) else MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        // PDF/Text Export Icon matching Image 3
                        IconButton(onClick = {
                            viewModel.showPopMessage(
                                type = PopMessageType.INFO,
                                title = "Export Notes",
                                message = "You have ${notes.size} active notes. You can export or backup your encrypted notes safely."
                            )
                        }) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "Export")
                        }

                        // Search Icon
                        IconButton(onClick = {
                            isSearchActive = !isSearchActive
                            if (!isSearchActive) viewModel.setSearchQuery("")
                        }) {
                            Icon(
                                imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        }

                        // Switch View (Grid vs Folder list)
                        IconButton(onClick = {
                            viewMode = if (viewMode == ViewDisplayMode.GRID) ViewDisplayMode.FOLDERS else ViewDisplayMode.GRID
                        }) {
                            Icon(
                                imageVector = if (viewMode == ViewDisplayMode.GRID) Icons.Default.Folder else Icons.Default.GridView,
                                contentDescription = "Toggle View"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            floatingActionButton = {
                // Edit FAB matching Image 1, 2, & 3
                FloatingActionButton(
                    onClick = onNavigateToCreate,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Create Note"
                    )
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (viewMode) {
                    ViewDisplayMode.FOLDERS -> {
                        // ColorNote Folder Tabs View (Image 1)
                        FolderListView(
                            folders = foldersList,
                            allNotes = notes,
                            onFolderSelected = { folder ->
                                viewModel.setSelectedCategory(folder.name)
                                viewMode = ViewDisplayMode.GRID
                            }
                        )
                    }

                    ViewDisplayMode.GRID -> {
                        // Samsung Notes Dark 2-column Grid View (Image 3)
                        if (notes.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.NoteAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.size(72.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "No notes match \"$searchQuery\"" else "No notes in this folder",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tap + to write a new note",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Pinned Notes Section
                                if (pinnedNotes.isNotEmpty()) {
                                    item(span = { GridItemSpan(2) }) {
                                        Text(
                                            text = "PINNED",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                                        )
                                    }

                                    items(pinnedNotes, key = { it.id }) { note ->
                                        SamsungNotesGridCard(
                                            note = note,
                                            onClick = {
                                                if (note.isLocked) {
                                                    onAuthenticateNote(note) {
                                                        onNavigateToEdit(note.id)
                                                    }
                                                } else {
                                                    onNavigateToEdit(note.id)
                                                }
                                            },
                                            onMoreClick = { selectedNoteForAction = note }
                                        )
                                    }
                                }

                                // Notes grouped by Month (matching Image 3: "Sept", "Aug", etc.)
                                notesByMonth.forEach { (monthName, monthNotes) ->
                                    item(span = { GridItemSpan(2) }) {
                                        Text(
                                            text = monthName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.padding(start = 4.dp, top = 12.dp)
                                        )
                                    }

                                    items(monthNotes, key = { it.id }) { note ->
                                        SamsungNotesGridCard(
                                            note = note,
                                            onClick = {
                                                if (note.isLocked) {
                                                    onAuthenticateNote(note) {
                                                        onNavigateToEdit(note.id)
                                                    }
                                                } else {
                                                    onNavigateToEdit(note.id)
                                                }
                                            },
                                            onMoreClick = { selectedNoteForAction = note }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dynamic Action Pop Menu Dialog
    selectedNoteForAction?.let { note ->
        DynamicActionMenuDialog(
            note = note,
            onDismiss = { selectedNoteForAction = null },
            onTogglePin = { viewModel.togglePin(note) },
            onToggleLock = {
                onAuthenticateNote(note) {
                    viewModel.toggleLock(note)
                }
            },
            onSelectColor = { color -> viewModel.updateColor(note, color) },
            onSetReminder = { selectedNoteForReminder = note },
            onShowStats = { selectedNoteForStats = note },
            onShare = { onShareNote(note) },
            onDelete = { viewModel.moveToTrash(note) }
        )
    }

    // Dynamic Reminder Picker Pop Dialog (invoked from 3-dots menu)
    selectedNoteForReminder?.let { note ->
        DynamicReminderPickerDialog(
            isOpen = true,
            currentReminder = note.reminderTimestamp,
            onDismiss = { selectedNoteForReminder = null },
            onSetReminder = { timestamp ->
                viewModel.setNoteReminder(note, timestamp)
                selectedNoteForReminder = null
            }
        )
    }

    // Dynamic Stats Pop Dialog
    selectedNoteForStats?.let { note ->
        DynamicStatsDialog(
            note = note,
            isOpen = true,
            onDismiss = { selectedNoteForStats = null }
        )
    }

    // Dynamic Folder Creation Dialog
    DynamicFolderDialog(
        isOpen = isFolderDialogOpen,
        onDismiss = { isFolderDialogOpen = false },
        onAddFolder = { newFolder ->
            foldersList = foldersList + newFolder
            viewModel.showPopMessage(
                type = PopMessageType.SUCCESS,
                title = "Folder Created",
                message = "Folder \"${newFolder.name}\" created successfully."
            )
        }
    )

    // Dynamic Pop Dialog for alerts & messages
    DynamicPopDialog(
        state = popState,
        onDismiss = { viewModel.dismissPopMessage() }
    )
}
