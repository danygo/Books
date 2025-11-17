package com.danielsenik.books.ui.screens.bookdetails

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.model.Person
import com.danielsenik.books.ui.screens.bookdetails.model.BookDetailsState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookDetailsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val sampleBook = Book(
        id = 84,
        title = "Frankenstein",
        authors = listOf(Person("Mary Shelley", 1797, 1851)),
        subjects = listOf(
            "Horror", "Gothic Fiction", "Frankenstein's monster"
        )
    )

    private fun startBookDetails(state: BookDetailsState) {
        composeRule.setContent {
            BookDetailsScreen(
                state = state
            )
        }
    }

    @Test
    fun loadingState_ShowsProgressIndicator() {
        startBookDetails(BookDetailsState(isLoading = true))
        composeRule.onNode(hasTestTag("LoadingIndicator")).assertExists()
    }

    @Test
    fun errorState_ShowsErrorMessage() {
        startBookDetails(BookDetailsState(book = null))
        composeRule.onNode(hasTestTag("ErrorMessage")).assertIsDisplayed()
    }

    @Test
    fun successState_ShowsBookDetails() {
        startBookDetails(BookDetailsState(sampleBook))
        composeRule.onNodeWithText("Frankenstein").assertIsDisplayed()
        composeRule.onNodeWithText("Mary Shelley").assertIsDisplayed()
        composeRule.onNodeWithText("1797 - 1851").assertIsDisplayed()
        composeRule.onNodeWithText("Horror").assertIsDisplayed()
    }
}