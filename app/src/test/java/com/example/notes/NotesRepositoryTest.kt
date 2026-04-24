package com.example.notes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.notes.data.Note
import com.example.notes.data.NoteDao
import com.example.notes.data.NotesRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * JUnit-тесты бизнес-слоя NotesRepository c использованием
 * in-memory-реализации NoteDao. Запуск: ./gradlew test
 */
class NotesRepositoryTest {

    private lateinit var dao: FakeNoteDao
    private lateinit var repo: NotesRepository

    @Before
    fun setUp() {
        dao = FakeNoteDao()
        repo = NotesRepository(dao)
    }

    @Test
    fun create_insertsNoteAndAssignsId() = runTest {
        val id = repo.create("Список покупок", "молоко, хлеб")
        val stored = repo.getById(id)
        assertNotNull(stored)
        assertEquals("Список покупок", stored!!.title)
        assertEquals("молоко, хлеб", stored.body)
        assertTrue(stored.id > 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun create_rejectsBlankTitle() = runTest {
        repo.create("   ", "any body")
    }

    @Test
    fun getAll_returnsAllStoredNotes() = runTest {
        repo.create("a", "a-body")
        repo.create("b", "b-body")
        repo.create("c", "c-body")
        assertEquals(3, repo.getAll().size)
    }

    @Test
    fun update_changesFieldsAndTouchesTimestamp() = runTest {
        val id = repo.create("было", "до")
        val original = repo.getById(id)!!
        Thread.sleep(5) // гарантируем разницу во времени
        val updated = repo.update(
            original.copy(title = "стало", body = "после")
        )
        assertEquals("стало", updated.title)
        assertEquals("после", updated.body)
        assertTrue(updated.updatedAt >= original.updatedAt)
    }

    @Test
    fun delete_removesNote() = runTest {
        val id = repo.create("временная", "")
        val note = repo.getById(id)!!
        repo.delete(note)
        assertNull(repo.getById(id))
    }

    @Test
    fun create_trimsWhitespace() = runTest {
        val id = repo.create("   с пробелами   ", "   тело   ")
        val stored = repo.getById(id)!!
        assertEquals("с пробелами", stored.title)
        assertEquals("тело", stored.body)
    }
}

/** Фейковая реализация DAO для модульных тестов — не использует Android. */
private class FakeNoteDao : NoteDao {
    private val storage = linkedMapOf<Long, Note>()
    private var autoId = 0L
    private val live = MutableLiveData<List<Note>>(emptyList())

    override fun observeAll(): LiveData<List<Note>> = live
    override suspend fun getAll(): List<Note> =
        storage.values.sortedByDescending { it.updatedAt }

    override suspend fun getById(id: Long): Note? = storage[id]

    override suspend fun insert(note: Note): Long {
        val id = if (note.id == 0L) ++autoId else note.id
        storage[id] = note.copy(id = id)
        live.postValue(getAll())
        return id
    }

    override suspend fun update(note: Note) {
        if (storage.containsKey(note.id)) {
            storage[note.id] = note
            live.postValue(getAll())
        }
    }

    override suspend fun delete(note: Note) {
        storage.remove(note.id)
        live.postValue(getAll())
    }

    override suspend fun clear() {
        storage.clear(); live.postValue(emptyList())
    }
}
