package com.danielsenik.books.domain.usecases

import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.domain.repository.BooksRepository
import io.mockk.coVerify
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SyncBookByIdUseCaseTest {

    private val mockRepository = mockk<BooksRepository>()
    private val useCase = SyncBookByIdUseCase(mockRepository)

    @Test
    fun `invoke calls repository syncBookById with correct id`() = runTest {
        coEvery { mockRepository.syncBookById(99) } returns flowOf(Resource.Success(Unit))
        useCase(99)
        coVerify(exactly = 1) { mockRepository.syncBookById(99) }
    }
}
