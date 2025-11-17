package com.danielsenik.books.data.local.model

import androidx.room.Entity

@Entity(
    tableName = "book_author_cross_ref",
    primaryKeys = ["bookId", "personId"]
)
data class BookAuthorCrossRef(
    val bookId: Int,
    val personId: Long
)
