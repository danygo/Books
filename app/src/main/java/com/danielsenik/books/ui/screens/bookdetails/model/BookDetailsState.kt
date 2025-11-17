package com.danielsenik.books.ui.screens.bookdetails.model

import com.danielsenik.books.domain.model.Book

data class BookDetailsState(
    val book : Book? = null,
    val isLoading : Boolean = false
)