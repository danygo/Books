package com.danielsenik.books.data.local.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class BookWithAuthors(
    @Embedded val book: BookEntity,
    @Relation(
        parentColumn = "bookId",
        entityColumn = "personId",
        associateBy = Junction(BookAuthorCrossRef::class)
    )
    val authors: List<PersonEntity>
)