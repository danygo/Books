package com.danielsenik.books.ui.screens.bookdetails.viewmodels

import androidx.lifecycle.SavedStateHandle
import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.usecases.GetBookByIdUseCase
import com.danielsenik.books.domain.usecases.SyncBookByIdUseCase
import com.danielsenik.books.ui.screens.bookdetails.model.BookDetailsState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getBookByIdUseCase: GetBookByIdUseCase
    private lateinit var syncBookByIdUseCase: SyncBookByIdUseCase
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: BookDetailsViewModel

    private val sampleBook = Book(
        id = 1,
        title = "Sample Book",
        authors = emptyList(),
        subjects = emptyList()
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        getBookByIdUseCase = mockk()
        syncBookByIdUseCase = mockk(relaxed = true)
        savedStateHandle = SavedStateHandle(mapOf("bookId" to 1))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // -------------------------------------------------------
    // TEST: Loading → Success flow populates BookDetailsState
    // -------------------------------------------------------
    @Test
    fun `init loads book successfully`() = runTest(testDispatcher) {
        // Arrange
        coEvery { getBookByIdUseCase.invoke(1) } returns flow {
            emit(Resource.Loading(null))
            emit(Resource.Success(sampleBook))
        }

        // Act
        viewModel = BookDetailsViewModel(
            savedStateHandle,
            getBookByIdUseCase,
            syncBookByIdUseCase
        )
        advanceUntilIdle()

        // Assert BookDetailsState
        val value = viewModel.state.value

        assertFalse(value.isLoading)
        assertEquals(sampleBook, value.book)

        // syncBook is silent but must be called
        coVerify(exactly = 1) { syncBookByIdUseCase.invoke(1) }
    }

    // -------------------------------------------------------
    // TEST: Loading → Error updates state with error data only
    // -------------------------------------------------------
    @Test
    fun `init handles error when fetching book`() = runTest(testDispatcher) {
        val error = Throwable("Error loading book")

        coEvery { getBookByIdUseCase.invoke(1) } returns flow {
            emit(Resource.Loading(null))
            emit(Resource.Error(null, error))
        }

        viewModel = BookDetailsViewModel(
            savedStateHandle,
            getBookByIdUseCase,
            syncBookByIdUseCase
        )
        advanceUntilIdle()

        val value = viewModel.state.value

        // isLoading must be false after error
        assertFalse(value.isLoading)

        // book remains null because result.data = null in error
        assertEquals(null, value.book)
    }

    // -------------------------------------------------------
    // TEST: syncBook is called during init and ignored by UI
    // -------------------------------------------------------
    @Test
    fun `syncBook is called during init`() = runTest(testDispatcher) {
        coEvery { getBookByIdUseCase.invoke(1) } returns flow {
            emit(Resource.Success(sampleBook))
        }

        viewModel = BookDetailsViewModel(
            savedStateHandle,
            getBookByIdUseCase,
            syncBookByIdUseCase
        )
        advanceUntilIdle()

        // Must be called once
        coVerify(exactly = 1) { syncBookByIdUseCase.invoke(1) }

        // UI state should still match the successful load
        val state = viewModel.state.value
        assertEquals(sampleBook, state.book)
        assertFalse(state.isLoading)
    }
}
