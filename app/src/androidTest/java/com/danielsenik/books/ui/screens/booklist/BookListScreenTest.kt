package com.danielsenik.books.ui.screens.booklist

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.model.Person
import com.danielsenik.books.ui.screens.booklist.model.BookListState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun startBookList(state: BookListState, onItemClick: (Int) -> Unit = {}) {
        composeRule.setContent {
            BookListScreen(
                state = state,
                onItemClick = onItemClick
            )
        }
    }

    private val sampleBooks = listOf(
        Book(
            id = 1,
            title = "Test Book 1",
            authors = listOf(Person("Author A", 1900, 1950)),
            subjects = emptyList()
        ),
        Book(
            id = 2,
            title = "Test Book 2",
            authors = listOf(Person("Author B", 1920, 1980)),
            subjects = emptyList()
        )
    )

    @Test
    fun loadingState_ShowsProgressIndicator() {
        startBookList(BookListState(isLoading = true))
        composeRule.onNode(isRoot()).assertExists()
        composeRule.onNode(hasTestTag("LoadingIndicator")).assertExists()
    }

    @Test
    fun successState_ShowsListItems() {
        startBookList(BookListState(sampleBooks))
        composeRule.onNodeWithText("Test Book 1").assertExists()
        composeRule.onNodeWithText("Test Book 2").assertExists()
        composeRule.onNodeWithText("Author A").assertExists()
        composeRule.onNodeWithText("Author B").assertExists()
    }

    @Test
    fun clickingBookItem_TriggersCallback() {
        var clickedId: Int? = null

        startBookList(
            state = BookListState(sampleBooks),
            onItemClick = { clickedId = it }
        )

        composeRule.onNodeWithText("Test Book 1").performClick()

        assert(clickedId == 1)
    }

    @Test
    fun bookListItem_DisplaysTitleAndAuthor() {
        val book = sampleBooks.first()
        startBookList(BookListState(listOf(book)))
        composeRule.onNodeWithText("Test Book 1").assertExists()
        composeRule.onNodeWithText("Author A").assertExists()
    }
}