package com.gpnotes.app.data.repository

import com.gpnotes.app.data.local.NoteDao
import com.gpnotes.app.data.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Repository providing a single source of truth for notes data.
 */
class NoteRepository(private val noteDao: NoteDao) {

    val allActiveNotes: Flow<List<Note>> = noteDao.getAllActiveNotes()
    val trashNotes: Flow<List<Note>> = noteDao.getTrashNotes()

    suspend fun getNoteById(id: Long): Note? = noteDao.getNoteById(id)

    suspend fun insert(note: Note): Long = noteDao.insert(note)

    suspend fun update(note: Note) = noteDao.update(note)

    suspend fun delete(note: Note) = noteDao.delete(note)

    suspend fun moveToTrash(id: Long) = noteDao.moveToTrash(id)

    suspend fun restoreFromTrash(id: Long) = noteDao.restoreFromTrash(id)

    suspend fun emptyTrash() = noteDao.emptyTrash()

    suspend fun deleteAllNotes() = noteDao.deleteAllNotes()

    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)
}
