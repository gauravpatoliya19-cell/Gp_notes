package com.gpnotes.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gpnotes.app.data.repository.NoteRepository
import com.gpnotes.app.security.SecurityManager
import com.gpnotes.app.service.ReminderScheduler

class NotesViewModelFactory(
    private val repository: NoteRepository,
    private val securityManager: SecurityManager,
    private val reminderScheduler: ReminderScheduler
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            return NotesViewModel(repository, securityManager, reminderScheduler) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
