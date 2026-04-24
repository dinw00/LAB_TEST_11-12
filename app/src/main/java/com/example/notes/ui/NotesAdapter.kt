package com.example.notes.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.notes.data.Note
import com.example.notes.databinding.ItemNoteBinding
import java.text.DateFormat
import java.util.Date

class NotesAdapter(
    private val onClick: (Note) -> Unit,
    private val onLongClick: (Note) -> Unit,
) : ListAdapter<Note, NotesAdapter.NoteVH>(DIFF) {

    class NoteVH(val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteVH {
        val b = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NoteVH(b)
    }

    override fun onBindViewHolder(holder: NoteVH, position: Int) {
        val note = getItem(position)
        holder.binding.title.text = note.title
        holder.binding.preview.text = note.body
        holder.binding.date.text = DateFormat.getDateTimeInstance(
            DateFormat.SHORT, DateFormat.SHORT
        ).format(Date(note.updatedAt))
        holder.itemView.setOnClickListener { onClick(note) }
        holder.itemView.setOnLongClickListener {
            onLongClick(note); true
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Note>() {
            override fun areItemsTheSame(o: Note, n: Note) = o.id == n.id
            override fun areContentsTheSame(o: Note, n: Note) = o == n
        }
    }
}
