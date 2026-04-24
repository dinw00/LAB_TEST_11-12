package com.example.notes

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.notes.data.Note
import com.example.notes.data.NoteDatabase
import com.example.notes.data.NotesRepository
import com.example.notes.databinding.ActivityNoteEditBinding
import com.example.notes.ui.NotesViewModel
import kotlinx.coroutines.launch

class NoteEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "note_id"
    }

    private lateinit var binding: ActivityNoteEditBinding
    private val vm: NotesViewModel by viewModels()

    private var editingNote: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getLongExtra(EXTRA_ID, -1L)
        if (id > 0) loadExisting(id)

        binding.btnSave.setOnClickListener { save() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun loadExisting(id: Long) {
        lifecycleScope.launch {
            val dao = NoteDatabase.getInstance(application).noteDao()
            val note = NotesRepository(dao).getById(id)
            editingNote = note
            note?.let {
                binding.titleInput.setText(it.title)
                binding.bodyInput.setText(it.body)
            }
        }
    }

    private fun save() {
        val title = binding.titleInput.text?.toString().orEmpty()
        val body = binding.bodyInput.text?.toString().orEmpty()
        if (title.isBlank()) {
            binding.titleLayout.error =
                getString(R.string.error_title_required)
            return
        }
        val existing = editingNote
        if (existing == null) {
            vm.createNote(title, body)
            Toast.makeText(this, R.string.msg_created,
                Toast.LENGTH_SHORT).show()
        } else {
            vm.updateNote(existing.copy(title = title, body = body))
            Toast.makeText(this, R.string.msg_updated,
                Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
