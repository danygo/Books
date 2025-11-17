package com.danielsenik.books.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = false) val bookId: Int,
    val title: String? = null,
    val subjects: List<String>? = null
)
