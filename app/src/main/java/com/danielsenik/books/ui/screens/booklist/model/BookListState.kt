package com.danielsenik.books.ui.screens.booklist.model

import com.danielsenik.books.domain.model.Book

data class BookListState(
    val books : List<Book> = emptyList(),
    val isLoading : Boolean = false
)