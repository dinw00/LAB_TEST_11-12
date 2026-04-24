package com.example.notes

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.notes.data.Note
import com.example.notes.data.NoteDao
import com.example.notes.data.NoteDatabase
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Инструментальные тесты DAO на настоящей Room-БД в памяти.
 * Запуск: ./gradlew connectedAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class NoteDaoTest {

    private lateinit var db: NoteDatabase
    private lateinit var dao: NoteDao

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, NoteDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.noteDao()
    }

    @After
    fun tearDown() { db.close() }

    @Test
    fun insertAndRead() = runTest {
        val id = dao.insert(Note(title = "t", body = "b"))
        val stored = dao.getById(id)
        assertNotNull(stored)
        assertEquals("t", stored!!.title)
    }

    @Test
    fun getAll_orderedByUpdatedAtDesc() = runTest {
        dao.insert(Note(title = "old", body = "", updatedAt = 1L))
        dao.insert(Note(title = "new", body = "", updatedAt = 2L))
        val all = dao.getAll()
        assertEquals(listOf("new", "old"), all.map { it.title })
    }

    @Test
    fun update_persistsChanges() = runTest {
        val id = dao.insert(Note(title = "a", body = ""))
        val original = dao.getById(id)!!
        dao.update(original.copy(title = "b"))
        assertEquals("b", dao.getById(id)!!.title)
    }

    @Test
    fun delete_removesNote() = runTest {
        val id = dao.insert(Note(title = "x", body = ""))
        dao.delete(dao.getById(id)!!)
        assertNull(dao.getById(id))
    }
}
