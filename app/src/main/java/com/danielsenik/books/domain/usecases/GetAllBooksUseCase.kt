package com.danielsenik.books.domain.usecases

import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.repository.BooksRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllBooksUseCase @Inject constructor(
    val booksRepository: BooksRepository
) {
    operator fun invoke(): Flow<Resource<List<Book>>> = booksRepository.getBooks()
}