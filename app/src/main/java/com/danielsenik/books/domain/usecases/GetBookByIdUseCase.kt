package com.danielsenik.books.domain.usecases

import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.repository.BooksRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBookByIdUseCase @Inject constructor(
    private val booksRepository: BooksRepository
) {
    operator fun invoke(bookId: Int): Flow<Resource<Book>> = booksRepository.getBookById(bookId)
}