package com.gpnotes.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gpnotes.app.data.model.Note
import com.gpnotes.app.data.model.ReminderStatus
import com.gpnotes.app.data.repository.NoteRepository
import com.gpnotes.app.security.SecurityManager
import com.gpnotes.app.service.ReminderScheduler
import com.gpnotes.app.ui.components.DynamicPopState
import com.gpnotes.app.ui.components.PopMessageType
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NotesViewModel(
    private val repository: NoteRepository,
    val securityManager: SecurityManager,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    // Dynamic Pop Dialog State
    private val _popDialogState = MutableStateFlow(DynamicPopState())
    val popDialogState = _popDialogState.asStateFlow()

    // Dynamic Due & Overdue Notes Dialog Visibility
    private val _isDueNotesDialogOpen = MutableStateFlow(false)
    val isDueNotesDialogOpen = _isDueNotesDialogOpen.asStateFlow()

    // All active notes from repository
    val activeNotes: StateFlow<List<Note>> = combine(
        repository.allActiveNotes,
        _searchQuery,
        _selectedCategory
    ) { notes, query, category ->
        notes.filter { note ->
            val matchesCategory = (category == "All") || (note.category.equals(category, ignoreCase = true))
            val matchesQuery = query.isBlank() ||
                    note.title.contains(query, ignoreCase = true) ||
                    (!note.isLocked && note.content.contains(query, ignoreCase = true)) ||
                    note.category.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Overdue notes list ("date vy jay toy")
    val overdueNotes: StateFlow<List<Note>> = repository.allActiveNotes.map { notes ->
        notes.filter { it.getReminderStatus() == ReminderStatus.OVERDUE }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Approaching notes list ("date paasse aave")
    val approachingNotes: StateFlow<List<Note>> = repository.allActiveNotes.map { notes ->
        notes.filter { it.getReminderStatus() == ReminderStatus.APPROACHING }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Trashed notes
    val trashNotes: StateFlow<List<Note>> = repository.trashNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Search & Filters ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    // --- Dynamic Pop Messages ---
    fun showPopMessage(
        type: PopMessageType,
        title: String,
        message: String,
        positiveText: String = "OK",
        negativeText: String? = null,
        onPositive: () -> Unit = {},
        onNegative: (() -> Unit)? = null
    ) {
        _popDialogState.value = DynamicPopState(
            isVisible = true,
            type = type,
            title = title,
            message = message,
            positiveText = positiveText,
            negativeText = negativeText,
            onPositive = onPositive,
            onNegative = onNegative
        )
    }

    fun dismissPopMessage() {
        _popDialogState.value = _popDialogState.value.copy(isVisible = false)
    }

    fun openDueNotesDialog() {
        _isDueNotesDialogOpen.value = true
    }

    fun closeDueNotesDialog() {
        _isDueNotesDialogOpen.value = false
    }

    /**
     * Checks if any notes are overdue ("vy jay toy") or approaching ("paasse aave")
     * and shows a dynamic alert pop message.
     */
    fun checkDueNotesAndPrompt() {
        viewModelScope.launch {
            val overdue = overdueNotes.value
            val approaching = approachingNotes.value

            if (overdue.isNotEmpty()) {
                showPopMessage(
                    type = PopMessageType.WARNING,
                    title = "⚠️ Overdue Notes Alert!",
                    message = "You have ${overdue.size} note(s) whose due date has passed. Tap View to inspect or reschedule.",
                    positiveText = "View Overdue",
                    negativeText = "Dismiss",
                    onPositive = { openDueNotesDialog() }
                )
            } else if (approaching.isNotEmpty()) {
                showPopMessage(
                    type = PopMessageType.INFO,
                    title = "⏰ Notes Due Soon!",
                    message = "You have ${approaching.size} note(s) approaching their due date today.",
                    positiveText = "View Reminders",
                    negativeText = "Dismiss",
                    onPositive = { openDueNotesDialog() }
                )
            }
        }
    }

    // --- Date & Reminder Actions ---

    fun setNoteReminder(note: Note, timestamp: Long?) {
        viewModelScope.launch {
            val updated = note.copy(
                reminderTimestamp = timestamp,
                isCompleted = false,
                updatedAt = System.currentTimeMillis()
            )
            repository.update(updated)

            if (timestamp != null) {
                reminderScheduler.scheduleReminder(updated)
                showPopMessage(
                    type = PopMessageType.SUCCESS,
                    title = "Reminder Scheduled",
                    message = "Dynamic reminder set for \"${note.title.ifBlank { "Note" }}\"."
                )
            } else {
                reminderScheduler.cancelReminder(note.id)
                showPopMessage(
                    type = PopMessageType.INFO,
                    title = "Reminder Removed",
                    message = "Reminder cleared for \"${note.title.ifBlank { "Note" }}\"."
                )
            }
        }
    }

    fun snoozeNote(note: Note, snoozeTimestamp: Long) {
        viewModelScope.launch {
            val updated = note.copy(
                reminderTimestamp = snoozeTimestamp,
                isCompleted = false,
                updatedAt = System.currentTimeMillis()
            )
            repository.update(updated)
            reminderScheduler.scheduleReminder(updated)

            showPopMessage(
                type = PopMessageType.INFO,
                title = "Reminder Snoozed",
                message = "\"${note.title.ifBlank { "Note" }}\" snoozed successfully."
            )
        }
    }

    fun markNoteCompleted(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(
                isCompleted = true,
                updatedAt = System.currentTimeMillis()
            )
            repository.update(updated)
            reminderScheduler.cancelReminder(note.id)

            showPopMessage(
                type = PopMessageType.SUCCESS,
                title = "Marked as Done",
                message = "\"${note.title.ifBlank { "Note" }}\" marked completed."
            )
        }
    }

    // --- CRUD Operations ---

    fun saveNote(
        id: Long = 0,
        title: String,
        content: String,
        category: String,
        color: Long,
        isPinned: Boolean,
        isLocked: Boolean,
        reminderTimestamp: Long? = null,
        onComplete: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val contentToStore = if (isLocked) {
                securityManager.encrypt(content)
            } else {
                content
            }

            val note = Note(
                id = id,
                title = title.trim(),
                content = contentToStore,
                category = category,
                color = color,
                isPinned = isPinned,
                isLocked = isLocked,
                isEncrypted = isLocked,
                isTrash = false,
                reminderTimestamp = reminderTimestamp,
                updatedAt = System.currentTimeMillis()
            )

            val newId = if (id == 0L) {
                val insertedId = repository.insert(note)
                val insertedNote = note.copy(id = insertedId)
                if (reminderTimestamp != null) {
                    reminderScheduler.scheduleReminder(insertedNote)
                }
                insertedId
            } else {
                repository.update(note)
                if (reminderTimestamp != null) {
                    reminderScheduler.scheduleReminder(note)
                } else {
                    reminderScheduler.cancelReminder(note.id)
                }
                id
            }

            showPopMessage(
                type = PopMessageType.SUCCESS,
                title = "Note Saved",
                message = "Note \"${if (title.isNotBlank()) title else "Untitled"}\" has been saved securely."
            )
            onComplete(newId)
        }
    }

    suspend fun loadDecryptedNote(id: Long): Note? {
        val note = repository.getNoteById(id) ?: return null
        return if (note.isLocked && note.content.isNotEmpty()) {
            note.copy(content = securityManager.decrypt(note.content))
        } else {
            note
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis())
            repository.update(updated)
            showPopMessage(
                type = PopMessageType.INFO,
                title = if (updated.isPinned) "Pinned to Top" else "Unpinned",
                message = "\"${note.title.ifBlank { "Note" }}\" is now ${if (updated.isPinned) "pinned at the top." else "unpinned."}"
            )
        }
    }

    fun toggleLock(note: Note) {
        viewModelScope.launch {
            val targetLockState = !note.isLocked
            val contentConverted = if (targetLockState) {
                securityManager.encrypt(note.content)
            } else {
                securityManager.decrypt(note.content)
            }

            val updated = note.copy(
                isLocked = targetLockState,
                isEncrypted = targetLockState,
                content = contentConverted,
                updatedAt = System.currentTimeMillis()
            )
            repository.update(updated)

            showPopMessage(
                type = if (targetLockState) PopMessageType.WARNING else PopMessageType.SUCCESS,
                title = if (targetLockState) "Note Locked" else "Note Unlocked",
                message = if (targetLockState)
                    "Note is now protected with Biometric & AES-256 GCM encryption."
                else
                    "Note security removed. Content is decrypted."
            )
        }
    }

    fun updateColor(note: Note, colorLong: Long) {
        viewModelScope.launch {
            val updated = note.copy(color = colorLong, updatedAt = System.currentTimeMillis())
            repository.update(updated)
        }
    }

    fun moveToTrash(note: Note) {
        viewModelScope.launch {
            repository.moveToTrash(note.id)
            reminderScheduler.cancelReminder(note.id)
            showPopMessage(
                type = PopMessageType.INFO,
                title = "Moved to Trash",
                message = "\"${note.title.ifBlank { "Note" }}\" moved to Recycle Bin.",
                positiveText = "Undo",
                negativeText = "Dismiss",
                onPositive = { restoreFromTrash(note) }
            )
        }
    }

    fun restoreFromTrash(note: Note) {
        viewModelScope.launch {
            repository.restoreFromTrash(note.id)
            note.reminderTimestamp?.let {
                reminderScheduler.scheduleReminder(note)
            }
            showPopMessage(
                type = PopMessageType.SUCCESS,
                title = "Restored",
                message = "\"${note.title.ifBlank { "Note" }}\" has been restored to active notes."
            )
        }
    }

    fun deletePermanently(note: Note) {
        viewModelScope.launch {
            repository.delete(note)
            reminderScheduler.cancelReminder(note.id)
            showPopMessage(
                type = PopMessageType.INFO,
                title = "Deleted Permanently",
                message = "The note was permanently erased."
            )
        }
    }

    fun confirmEmptyTrash() {
        showPopMessage(
            type = PopMessageType.CONFIRM,
            title = "Empty Recycle Bin?",
            message = "Are you sure you want to permanently delete all notes in Trash? This action cannot be undone.",
            positiveText = "Empty Trash",
            negativeText = "Cancel",
            onPositive = {
                viewModelScope.launch {
                    repository.emptyTrash()
                    showPopMessage(
                        type = PopMessageType.SUCCESS,
                        title = "Recycle Bin Emptied",
                        message = "All trashed notes have been erased."
                    )
                }
            }
        )
    }

    fun confirmClearAllNotes() {
        showPopMessage(
            type = PopMessageType.CONFIRM,
            title = "Clear All Notes?",
            message = "Are you sure you want to delete all notes and reminders? This will erase all data permanently.",
            positiveText = "Delete All",
            negativeText = "Cancel",
            onPositive = {
                viewModelScope.launch {
                    repository.deleteAllNotes()
                    showPopMessage(
                        type = PopMessageType.SUCCESS,
                        title = "All Notes Removed",
                        message = "All notes have been cleared successfully."
                    )
                }
            }
        )
    }
}
