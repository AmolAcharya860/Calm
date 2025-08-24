package org.mindquotes.calm.data

import kotlinx.coroutines.flow.Flow
import org.mindquotes.calm.entity.Note
import org.mindquotes.calm.entity.NoteDao

class NoteRepository(private val noteDao: NoteDao) {

    fun getAllNotes() : Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun insertNote(note: Note) {
        noteDao.insertNote(note)
    }

    suspend fun deleteNote(note: Note) {
        noteDao.deleteNote(note)
    }

    suspend fun updateNote(note: Note) {
        noteDao.updateNote(note)
    }
}