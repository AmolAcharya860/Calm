package org.mindquotes.calm.data

import android.util.Log
import com.google.api.client.http.ByteArrayContent
import com.google.api.services.drive.Drive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.mindquotes.calm.entity.Note
import org.mindquotes.calm.entity.NoteDao

class NoteRepository(
    private val noteDao: NoteDao,
    private val driveService: Drive?
) {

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

    private suspend fun syncNoteToDrive(note: Note) = withContext(Dispatchers.IO) {
        if (driveService == null) return@withContext

        try {
            // Convert Note → JSON
            val json = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("timestamp", note.timestamp)
            }.toString()

            val fileContent = ByteArrayContent.fromString("application/json", json)

            val metadata = com.google.api.services.drive.model.File().apply {
                name = "note_${note.id}.json"
                parents = listOf("appDataFolder") // app-specific hidden folder
            }

            driveService.files().create(metadata, fileContent)
                .setFields("id")
                .execute()

            Log.d("DriveSync", "Note ${note.id} uploaded successfully")

        } catch (e: Exception) {
            Log.e("DriveSync", "Failed to upload note", e)
        }
    }

    suspend fun restoreNotesFromDrive() = withContext(Dispatchers.IO) {
        if (driveService == null) return@withContext

        try {
            // 1. List all JSON files in appDataFolder
            val result = driveService.files().list()
                .setSpaces("appDataFolder")
                .setFields("files(id, name)")
                .execute()

            val files = result.files ?: emptyList()
            Log.d("DriveSync", "Found ${files.size} notes in Drive")

            for (file in files) {
                try {
                    // 2. Download content
                    val stream = driveService.files().get(file.id)
                        .executeMediaAsInputStream()

                    val json = stream.bufferedReader().use { it.readText() }

                    // 3. Parse JSON → Note
                    val obj = JSONObject(json)
                    val note = Note(
                        id = obj.getInt("id"),
                        title = obj.getString("title"),
                        content = obj.getString("content"),
                        timestamp = obj.getLong("timestamp")
                    )

                    // 4. Insert into Room (upsert if exists)
                    noteDao.insertNote(note)

                    Log.d("DriveSync", "Restored note ${note.id} from Drive")
                } catch (ex: Exception) {
                    Log.e("DriveSync", "Failed to restore file ${file.name}", ex)
                }
            }
        } catch (e: Exception) {
            Log.e("DriveSync", "Failed to restore notes", e)
        }
    }

}