package com.danielsenik.books.domain.usecases

import com.danielsenik.books.domain.repository.BooksRepository
import javax.inject.Inject

class SyncBookByIdUseCase @Inject constructor(
    private val booksRepository: BooksRepository
) {
    suspend operator fun invoke(bookId: Int) = booksRepository.syncBookById(bookId)
}