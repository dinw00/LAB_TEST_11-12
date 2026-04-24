package com.example.notes.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Доменная сущность «Заметка». Хранится в Room.
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis(),
)
