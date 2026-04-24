package com.example.notes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.notes.data.Note
import com.example.notes.data.NoteDatabase
import com.example.notes.data.NotesRepository
import kotlinx.coroutines.launch

class NotesViewModel(app: Application) : AndroidViewModel(app) {

    private val repo: NotesRepository =
        NotesRepository(NoteDatabase.getInstance(app).noteDao())

    val notes: LiveData<List<Note>> = repo.observeAll()

    fun createNote(title: String, body: String) {
        viewModelScope.launch { repo.create(title, body) }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch { repo.update(note) }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { repo.delete(note) }
    }
}
