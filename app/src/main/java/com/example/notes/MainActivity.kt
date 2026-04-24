package com.example.notes

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notes.data.Note
import com.example.notes.databinding.ActivityMainBinding
import com.example.notes.ui.NotesAdapter
import com.example.notes.ui.NotesViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val vm: NotesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = NotesAdapter(
            onClick = { openEdit(it.id) },
            onLongClick = { confirmDelete(it) }
        )
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        vm.notes.observe(this) { items ->
            adapter.submitList(items)
            binding.emptyView.visibility =
                if (items.isEmpty()) android.view.View.VISIBLE
                else android.view.View.GONE
        }

        binding.fabAdd.setOnClickListener { openEdit(-1L) }
    }

    private fun openEdit(id: Long) {
        val i = Intent(this, NoteEditActivity::class.java)
        i.putExtra(NoteEditActivity.EXTRA_ID, id)
        startActivity(i)
    }

    private fun confirmDelete(note: Note) {
        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(getString(R.string.confirm_delete_msg, note.title))
            .setPositiveButton(R.string.action_delete) { _, _ ->
                vm.deleteNote(note)
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }
}
