package com.danielsenik.books.domain.usecases

import app.cash.turbine.test
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.repository.BooksRepository
import com.danielsenik.books.core.util.Resource
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetBookByIdUseCaseTest {
    private val mockRepository = mockk<BooksRepository>()
    private val useCase = GetBookByIdUseCase(mockRepository)

    private val sampleBook = Book(
        id = 99,
        title = "Test Book",
        authors = emptyList(),
        subjects = emptyList()
    )

    @Test
    fun `invoke returns flow from repository for given bookId`() = runTest {
        // Arrange
        val expectedFlow = flowOf(Resource.Success(sampleBook))
        every { mockRepository.getBookById(99) } returns expectedFlow

        // Act & Assert
        useCase(99).test {
            val emission = awaitItem()

            assert(emission is Resource.Success)
            assert((emission as Resource.Success).data == sampleBook)

            awaitComplete()
        }

        // Verify repository called exactly once with correct id
        verify(exactly = 1) { mockRepository.getBookById(99) }
    }
}
