package com.danielsenik.books.domain.model

data class Book(
    val id: Int,
    val title: String? = null,
    val authors: List<Person>? = null,
    val subjects: List<String>? = null
)