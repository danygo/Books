package com.danielsenik.books.data.mappers

import com.danielsenik.books.data.local.model.BookEntity
import com.danielsenik.books.data.local.model.BookWithAuthors
import com.danielsenik.books.data.remote.model.BookDto
import com.danielsenik.books.domain.model.Book

fun List<BookDto>.toDomain(): List<Book> = map {
    it.toDomain()
}

fun BookDto.toDomain() = Book(
    id,
    title,
    authors?.toDomain(),
    subjects
)

fun List<BookDto>.toBookEntities(): List<BookEntity> = map {
    it.toBookEntity()
}

fun BookDto.toBookEntity() = BookEntity(
    id,
    title,
    subjects
)

fun List<BookWithAuthors>.toBooks() = map {
    it.toBook()
}

fun BookWithAuthors.toBook() = Book(
    book.bookId,
    book.title,
    authors.toPersons(),
    book.subjects
)