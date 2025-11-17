package com.danielsenik.books.domain.usecases

import app.cash.turbine.test
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.repository.BooksRepository
import com.danielsenik.books.core.util.Resource
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetAllBooksUseCaseTest {
    private val mockRepository = mockk<BooksRepository>()
    private val useCase = GetAllBooksUseCase(mockRepository)

    private val sampleBooks = listOf(
        Book(
            1,
            "Test Book",
            emptyList(),
            emptyList()
        )
    )

    @Test
    fun `invoke returns flow from repository`() = runTest {
        // Arrange
        val expectedFlow = flowOf(Resource.Success(sampleBooks))
        every { mockRepository.getBooks() } returns expectedFlow

        // Act
        val flow = useCase()

        // Assert
        flow.test {
            val emission = awaitItem()

            assert(emission is Resource.Success)
            assertEquals(sampleBooks, (emission as Resource.Success).data)

            awaitComplete()
        }

        verify(exactly = 1) { mockRepository.getBooks() }
    }
}
