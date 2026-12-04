package com.gpnotes.app

import android.app.Application
import com.gpnotes.app.data.local.NoteDatabase
import com.gpnotes.app.data.repository.NoteRepository
import com.gpnotes.app.security.SecurityManager
import com.gpnotes.app.service.ReminderScheduler

class GPNotesApp : Application() {

    val database by lazy { NoteDatabase.getDatabase(this) }
    val repository by lazy { NoteRepository(database.noteDao()) }
    val securityManager by lazy { SecurityManager(this) }
    val reminderScheduler by lazy { ReminderScheduler(this) }

    override fun onCreate() {
        super.onCreate()
    }
}
