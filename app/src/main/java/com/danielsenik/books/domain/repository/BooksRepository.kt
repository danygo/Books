package com.danielsenik.books.domain.repository

import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.data.remote.model.BookDto
import com.danielsenik.books.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BooksRepository {
    fun getBooks(): Flow<Resource<List<Book>>>

    fun getBookById(bookId: Int): Flow<Resource<Book>>

    fun fetchBooks(): Flow<Resource<List<BookDto>>>

    fun fetchBookById(bookId: Int): Flow<Resource<BookDto>>
    suspend fun syncBooks(): Flow<Resource<Unit>>
    suspend fun syncBookById(bookId: Int): Flow<Resource<Unit>>
}