package com.danielsenik.books.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "persons")
data class PersonEntity(
    @PrimaryKey(autoGenerate = true) val personId: Long = 0L,
    val name: String? = null,
    val birthYear: Long? = null,
    val deathYear: Long? = null
)
