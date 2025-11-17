package com.danielsenik.books.domain.repository

import app.cash.turbine.test
import com.danielsenik.books.data.local.dao.BookDao
import com.danielsenik.books.data.local.model.BookEntity
import com.danielsenik.books.data.local.model.BookWithAuthors
import com.danielsenik.books.data.local.model.PersonEntity
import com.danielsenik.books.data.remote.model.BookDto
import com.danielsenik.books.data.remote.model.BooksResponse
import com.danielsenik.books.data.remote.BooksService
import com.danielsenik.books.data.repository.BooksRepositoryImpl
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.core.util.Resource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class BooksRepositoryImplTest {

    private lateinit var repository: BooksRepositoryImpl
    private lateinit var booksService: BooksService
    private lateinit var bookDao : BookDao

    private val testDispatcher = StandardTestDispatcher()

    //dto
    private val sampleBookDto = BookDto(
        id = 1,
        title = "Sample Book",
        authors = emptyList(),
        subjects = emptyList()
    )

    //getBookById
    private val sampleGetBookByIdResponse = sampleBookDto

    private val sampleSuccessGetBookByIdResponse = Response.success(
        sampleGetBookByIdResponse
    )

    private val sampleErrorGetBookByIdResponse = Response.error<BookDto>(
        500,
        ResponseBody.Companion.create(null, "Server Error")
    )

    //getBooks
    private val sampleGetBooksResponse = BooksResponse(
        books = listOf(sampleBookDto)
    )

    private val sampleSuccessBooksResponse = Response.success(
        sampleGetBooksResponse
    )

    private val sampleErrorBooksResponse = Response.error<BooksResponse>(
        500,
        ResponseBody.Companion.create(null, "Server Error")
    )

    //entities
    private val sampleBookEntity = BookEntity(
        bookId = 1,
        title = "Sample Book",
        subjects = emptyList()
    )

    private val samplePersonEntity = PersonEntity(
        personId = 1,
        name = "Sample Person",
        birthYear = 1915,
        deathYear = 1990
    )

    private val sampleBookWithAuthorsEntity = BookWithAuthors(
        book = sampleBookEntity,
        authors = listOf(samplePersonEntity)
    )

    //ui
    private val sampleBook = Book(
        id = 1,
        title = "Sample Book",
        authors = emptyList(),
        subjects = emptyList()
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        booksService = mockk()
        bookDao = mockk(relaxed = true)

        repository = BooksRepositoryImpl(booksService, bookDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `getBookById returns Success when found`() = runTest(testDispatcher) {
        every { bookDao.getBookWithAuthors(1) } returns flowOf(sampleBookWithAuthorsEntity)

        repository.getBookById(1).test {
            val result = awaitItem() as Resource.Success
            assert(result.data.id == sampleBookEntity.bookId)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getBookById returns Error when not found`() = runTest(testDispatcher) {
        every { bookDao.getBookWithAuthors(1) } returns flowOf(null)

        repository.getBookById(1).test {
            val result = awaitItem()
            assert(result is Resource.Error)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `fetchBooks success`() = runTest {
        coEvery { booksService.getBooks() } returns sampleSuccessBooksResponse

        repository.fetchBooks().test {
            assert(awaitItem() is Resource.Loading)

            val success = awaitItem() as Resource.Success
            assert(success.data.first().id == sampleBookDto.id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `fetchBooks error`() = runTest {
        coEvery { booksService.getBooks() } returns sampleErrorBooksResponse

        repository.fetchBooks().test {
            assert(awaitItem() is Resource.Loading)

            val error = awaitItem() as Resource.Error
            assert(error.error.message!!.isNotEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `fetchBookById success`() = runTest(testDispatcher) {
        coEvery { booksService.getBookById(1) } returns Response.success(sampleBookDto)

        repository.fetchBookById(1).test {
            assert(awaitItem() is Resource.Loading)

            val success = awaitItem() as Resource.Success
            assert(success.data.id == sampleBookDto.id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `fetchBookById body null`() = runTest(testDispatcher) {
        coEvery { booksService.getBookById(1) } returns Response.success(null)

        repository.fetchBookById(1).test {
            assert(awaitItem() is Resource.Loading)

            val error = awaitItem() as Resource.Error
            assert(error.error.message!!.contains("Book not found"))

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `fetchBookById http error`() = runTest(testDispatcher) {
        coEvery { booksService.getBookById(1) } returns sampleErrorGetBookByIdResponse

        repository.fetchBookById(1).test {
            assert(awaitItem() is Resource.Loading)
            val error = awaitItem() as Resource.Error
            assert(error.error.message!!.isNotEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `syncBooks does nothing on error`() = runTest(testDispatcher) {
        coEvery { booksService.getBooks() } returns sampleErrorBooksResponse

        repository.syncBooks()

        coVerify(exactly = 0) {
            bookDao.insertBookWithAuthors(any(), any())
        }
    }

    @Test
    fun `syncBookById does nothing on error`() = runTest(testDispatcher) {
        coEvery { booksService.getBookById(1) } returns sampleErrorGetBookByIdResponse

        repository.syncBookById(1)

        coVerify(exactly = 0) {
            bookDao.insertBookWithAuthors(any(), any())
        }
    }
}