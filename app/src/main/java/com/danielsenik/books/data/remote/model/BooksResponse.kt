package com.danielsenik.books.data.remote.model

import com.google.gson.annotations.SerializedName

data class BooksResponse(
    @SerializedName("results") val books: List<BookDto>? = null
)