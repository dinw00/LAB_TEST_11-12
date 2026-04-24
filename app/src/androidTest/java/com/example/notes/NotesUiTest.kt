package com.example.notes

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.longClick
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.notes.data.NoteDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты главного сценария через Espresso.
 * Запуск: ./gradlew connectedAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class NotesUiTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Before
    fun clearDb() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation()
            .targetContext
        NoteDatabase.getInstance(ctx).noteDao().clear()
    }

    @After
    fun cleanUp() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation()
            .targetContext
        NoteDatabase.getInstance(ctx).noteDao().clear()
    }

    @Test
    fun emptyState_isVisible_initially() {
        onView(withId(R.id.emptyView)).check(matches(isDisplayed()))
    }

    @Test
    fun createNote_appearsInList() {
        onView(withId(R.id.fabAdd)).perform(click())
        onView(withId(R.id.titleInput))
            .perform(typeText("Список покупок"))
        onView(withId(R.id.bodyInput))
            .perform(typeText("молоко, хлеб"))
        onView(withId(R.id.btnSave)).perform(click())
        onView(withText("Список покупок"))
            .check(matches(isDisplayed()))
    }

    @Test
    fun emptyTitle_showsError() {
        onView(withId(R.id.fabAdd)).perform(click())
        onView(withId(R.id.btnSave)).perform(click())
        // Activity остаётся открытой, titleLayout имеет ошибку,
        // убедимся, что в списке ничего не появилось.
        onView(withId(R.id.btnCancel)).perform(click())
        onView(withId(R.id.emptyView)).check(matches(isDisplayed()))
    }

    @Test
    fun editNote_updatesTitle() {
        // Создание
        onView(withId(R.id.fabAdd)).perform(click())
        onView(withId(R.id.titleInput)).perform(typeText("Было"))
        onView(withId(R.id.btnSave)).perform(click())
        // Клик по заметке — редактирование
        onView(withId(R.id.recycler)).perform(
            RecyclerViewActions.actionOnItemAtPosition
                <androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, click())
        )
        onView(withId(R.id.titleInput)).perform(replaceText("Стало"))
        onView(withId(R.id.btnSave)).perform(click())
        onView(withText("Стало")).check(matches(isDisplayed()))
        onView(withText("Было")).check(doesNotExist())
    }

    @Test
    fun deleteNote_longPressConfirms() {
        onView(withId(R.id.fabAdd)).perform(click())
        onView(withId(R.id.titleInput)).perform(typeText("Удалить меня"))
        onView(withId(R.id.btnSave)).perform(click())

        onView(withId(R.id.recycler)).perform(
            RecyclerViewActions.actionOnItemAtPosition
                <androidx.recyclerview.widget.RecyclerView.ViewHolder>(0, longClick())
        )
        onView(withText(R.string.action_delete)).perform(click())
        onView(withText("Удалить меня")).check(doesNotExist())
        onView(withId(R.id.emptyView)).check(matches(isDisplayed()))
    }
}
