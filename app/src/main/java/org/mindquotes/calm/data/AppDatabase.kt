package org.mindquotes.calm.data

import androidx.room.Database
import androidx.room.RoomDatabase
import org.mindquotes.calm.entity.Note
import org.mindquotes.calm.entity.NoteDao

@Database(
    entities = [Note::class],
    version = 1,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}