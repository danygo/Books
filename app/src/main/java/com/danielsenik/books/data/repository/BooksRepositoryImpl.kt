package com.danielsenik.books.data.repository

import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.data.local.dao.BookDao
import com.danielsenik.books.data.mappers.toBook
import com.danielsenik.books.data.mappers.toBookEntity
import com.danielsenik.books.data.mappers.toBooks
import com.danielsenik.books.data.mappers.toPersonEntities
import com.danielsenik.books.data.remote.BooksService
import com.danielsenik.books.data.remote.model.BookDto
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.repository.BooksRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BooksRepositoryImpl @Inject constructor(
    private val booksService: BooksService,
    private val bookDao: BookDao
) : BooksRepository {
    override fun getBooks(): Flow<Resource<List<Book>>> = flow {
        val cached = bookDao.getAllBookWithAuthors().first().toBooks()

        emit(Resource.Loading(cached))

        val shouldFetch = cached.isEmpty()

        if (shouldFetch) {
            val sync = syncBooks().last()

            when (sync) {
                is Resource.Error -> {
                    emit(Resource.Error(cached, sync.error))
                }

                else -> Unit
            }
        }

        emitAll(
            bookDao.getAllBookWithAuthors().map { books ->
                Resource.Success(books.toBooks())
            }
        )
    }

    override fun getBookById(bookId: Int): Flow<Resource<Book>> = bookDao.getBookWithAuthors(bookId)
        .map { entity ->
            if (entity != null) {
                Resource.Success(entity.toBook())
            } else {
                Resource.Error(null, Throwable("Book not found"))
            }
        }

    override fun fetchBooks(): Flow<Resource<List<BookDto>>> = flow {
        emit(Resource.Loading(null))

        try {
            val result = booksService.getBooks()

            if (result.isSuccessful) {
                val books = result.body()?.books.orEmpty()
                emit(Resource.Success(books))
            } else {
                emit(
                    Resource.Error(
                        null,
                        Throwable("Error fetching books with error: ${result.message()}")
                    )
                )
            }
        } catch (e: Exception) {
            emit(Resource.Error(null, Throwable(e.message)))
        }
    }.flowOn(Dispatchers.IO)

    override fun fetchBookById(bookId: Int): Flow<Resource<BookDto>> = flow {
        emit(Resource.Loading(null))

        try {
            val result = booksService.getBookById(bookId)

            if (result.isSuccessful) {
                val book = result.body()

                if (book != null) {
                    emit(Resource.Success(book))
                } else {
                    emit(Resource.Error(null, Throwable("Book not found")))
                }
            } else {
                emit(
                    Resource.Error(
                        null,
                        Throwable("Error fetching book by id with error: ${result.message()}")
                    )
                )
            }
        } catch (e: Exception) {
            emit(Resource.Error(null, Throwable(e.message)))
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun syncBooks(): Flow<Resource<Unit>> = fetchBooks().map {
        when (it) {
            is Resource.Error -> Resource.Error(null, it.error)
            is Resource.Loading -> Resource.Loading(null)
            is Resource.Success -> {
                it.data.forEach { book ->
                    bookDao.insertBookWithAuthors(
                        book.toBookEntity(),
                        book.authors?.toPersonEntities().orEmpty()
                    )
                }

                Resource.Success(Unit)
            }
        }
    }

    override suspend fun syncBookById(bookId: Int): Flow<Resource<Unit>> =
        fetchBookById(bookId).map {
            when (it) {
                is Resource.Error -> Resource.Error(null, it.error)
                is Resource.Loading -> Resource.Loading(null)
                is Resource.Success -> {
                    val book = it.data
                    bookDao.insertBookWithAuthors(
                        book.toBookEntity(),
                        book.authors?.toPersonEntities().orEmpty()
                    )
                    Resource.Success(Unit)
                }
            }
        }
}