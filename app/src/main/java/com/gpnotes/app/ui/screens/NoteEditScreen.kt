package com.gpnotes.app.ui.screens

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gpnotes.app.data.model.Note
import com.gpnotes.app.data.model.NoteFolder
import com.gpnotes.app.ui.components.*
import com.gpnotes.app.ui.theme.NoteCardColors
import com.gpnotes.app.ui.viewmodel.NotesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(
    noteId: Long,
    viewModel: NotesViewModel,
    onNavigateBack: () -> Unit,
    onAuthenticateSecurity: (onSuccess: () -> Unit) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("IMPORTANT") }
    var color by remember { mutableStateOf(NoteCardColors[1].toArgb().toLong()) } // Default soft yellow notepad color
    var isPinned by remember { mutableStateOf(false) }
    var isLocked by remember { mutableStateOf(false) }
    var reminderTimestamp by remember { mutableStateOf<Long?>(null) }
    var isLinedPaper by remember { mutableStateOf(true) } // Ruled notepad line mode matching Image 1
    var createdAt by remember { mutableStateOf(System.currentTimeMillis()) }

    var isLoaded by remember { mutableStateOf(false) }
    var showColorPalette by remember { mutableStateOf(false) }
    var showStatsDialog by remember { mutableStateOf(false) }
    var showReminderPicker by remember { mutableStateOf(false) }

    // Load initial note if editing
    LaunchedEffect(noteId) {
        if (noteId != 0L) {
            val note = viewModel.loadDecryptedNote(noteId)
            if (note != null) {
                title = note.title
                content = note.content
                category = note.category
                color = note.color
                isPinned = note.isPinned
                isLocked = note.isLocked
                reminderTimestamp = note.reminderTimestamp
                createdAt = note.createdAt
            }
        }
        isLoaded = true
    }

    fun saveCurrentNote() {
        if (title.isNotBlank() || content.isNotBlank()) {
            viewModel.saveNote(
                id = noteId,
                title = title,
                content = content,
                category = category,
                color = color,
                isPinned = isPinned,
                isLocked = isLocked,
                reminderTimestamp = reminderTimestamp
            )
        }
    }

    val currentNoteObj = Note(
        id = noteId,
        title = title,
        content = content,
        category = category,
        color = color,
        isPinned = isPinned,
        isLocked = isLocked,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = {
                        saveCurrentNote()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back & Save")
                    }
                },
                actions = {
                    // Lined / Ruled Paper Toggle matching Image 1
                    IconButton(onClick = { isLinedPaper = !isLinedPaper }) {
                        Icon(
                            imageVector = if (isLinedPaper) Icons.Default.Subject else Icons.Default.Notes,
                            contentDescription = "Toggle Lines",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Pin toggle
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.PushPin else Icons.Default.PinInvoke,
                            contentDescription = "Pin",
                            tint = if (isPinned) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Security lock toggle (Biometric + AES-256)
                    IconButton(onClick = {
                        onAuthenticateSecurity {
                            isLocked = !isLocked
                        }
                    }) {
                        Icon(
                            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Security Lock",
                            tint = if (isLocked) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Dynamic Date Reminder picker
                    IconButton(onClick = { showReminderPicker = true }) {
                        Icon(
                            imageVector = if (reminderTimestamp != null) Icons.Default.AlarmOn else Icons.Default.Alarm,
                            contentDescription = "Set Reminder",
                            tint = if (reminderTimestamp != null) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Palette color selector
                    IconButton(onClick = { showColorPalette = !showColorPalette }) {
                        Icon(Icons.Default.Palette, contentDescription = "Card Color")
                    }

                    // Stats popup
                    IconButton(onClick = { showStatsDialog = true }) {
                        Icon(Icons.Default.Analytics, contentDescription = "Stats")
                    }

                    // Save button
                    Button(
                        onClick = {
                            saveCurrentNote()
                            onNavigateBack()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Save")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(color)
                )
            )
        },
        containerColor = Color(color)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            // Security Lock Banner
            if (isLocked) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEE2E2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Encrypted",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Secured with Hardware AES-256 GCM Encryption",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFB91C1C)
                        )
                    }
                }
            }

            // Expandable Color Palette
            if (showColorPalette) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        NoteCardColors.forEach { cardColor ->
                            val isSelected = color == cardColor.toArgb().toLong()
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(cardColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        color = cardColor.toArgb().toLong()
                                        showColorPalette = false
                                    }
                            )
                        }
                    }
                }
            }

            // Category Selector Chips (matching Image 1 folders)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(NoteFolder.DefaultFolders.map { it.name }) { cat ->
                    val isCatSelected = cat.equals(category, ignoreCase = true)
                    FilterChip(
                        selected = isCatSelected,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title input
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = {
                    Text(
                        text = "Title",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Black.copy(alpha = 0.4f)
                        )
                    )
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                ),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Divider(
                color = Color.Black.copy(alpha = 0.12f),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Content input with optional notepad lined background (Image 1 left screen)
            val lineStrokeColor = Color.Black.copy(alpha = 0.08f)
            TextField(
                value = content,
                onValueChange = { content = it },
                placeholder = {
                    Text(
                        text = "Start writing your note here...",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.Black.copy(alpha = 0.4f)
                        )
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF334155),
                    lineHeight = 28.sp
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .drawBehind {
                        if (isLinedPaper) {
                            val lineSpacing = 28.dp.toPx()
                            var y = lineSpacing
                            while (y < size.height) {
                                drawLine(
                                    color = lineStrokeColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                                y += lineSpacing
                            }
                        }
                    }
            )
        }
    }

    // Dynamic Stats Dialog
    DynamicStatsDialog(
        note = currentNoteObj,
        isOpen = showStatsDialog,
        onDismiss = { showStatsDialog = false }
    )

    // Dynamic Date & Time Reminder Picker Pop Dialog
    DynamicReminderPickerDialog(
        isOpen = showReminderPicker,
        currentReminder = reminderTimestamp,
        onDismiss = { showReminderPicker = false },
        onSetReminder = { newTimestamp ->
            reminderTimestamp = newTimestamp
        }
    )
}
