package com.danielsenik.books.ui.screens.booklist.viewmodels

import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.usecases.GetAllBooksUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookListViewModelTest {

    private lateinit var viewModel: BookListViewModel
    private lateinit var getAllBooksUseCase: GetAllBooksUseCase

    private val testDispatcher = StandardTestDispatcher()

    private val sampleBooks = listOf(
        Book(
            id = 1,
            title = "Sample Book",
            authors = emptyList(),
            subjects = emptyList()
        )
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getAllBooksUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `getBooks ends in Success when use case returns books`() = runTest(testDispatcher) {
        coEvery { getAllBooksUseCase.invoke() } returns flowOf(
            Resource.Loading(emptyList()),
            Resource.Success(sampleBooks)
        )

        viewModel = BookListViewModel(getAllBooksUseCase)

        advanceUntilIdle()

        val state = viewModel.state.value

        assertFalse(state.isLoading)
        assertEquals(sampleBooks, state.books)
    }

    @Test
    fun `getBooks ends in Error and updates state with data`() = runTest(testDispatcher) {
        val error = Throwable("Network error")

        coEvery { getAllBooksUseCase.invoke() } returns flowOf(
            Resource.Loading(emptyList()),
            Resource.Error(sampleBooks, error)
        )

        viewModel = BookListViewModel(getAllBooksUseCase)

        advanceUntilIdle()

        val state = viewModel.state.value

        assertFalse(state.isLoading)
        assertEquals(sampleBooks, state.books)
    }
}
