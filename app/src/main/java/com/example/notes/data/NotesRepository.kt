package com.example.notes.data

import androidx.lifecycle.LiveData

/**
 * Бизнес-слой над DAO. Удобная точка входа для ViewModel и тестов.
 * Все методы — suspend, чтобы операции не блокировали главный поток.
 */
class NotesRepository(private val dao: NoteDao) {

    fun observeAll(): LiveData<List<Note>> = dao.observeAll()

    suspend fun getAll(): List<Note> = dao.getAll()

    suspend fun getById(id: Long): Note? = dao.getById(id)

    suspend fun create(title: String, body: String): Long {
        require(title.isNotBlank()) { "Заголовок не может быть пустым" }
        return dao.insert(
            Note(title = title.trim(), body = body.trim())
        )
    }

    suspend fun update(note: Note): Note {
        require(note.title.isNotBlank()) { "Заголовок не может быть пустым" }
        val updated = note.copy(
            title = note.title.trim(),
            body = note.body.trim(),
            updatedAt = System.currentTimeMillis()
        )
        dao.update(updated)
        return updated
    }

    suspend fun delete(note: Note) = dao.delete(note)
}
