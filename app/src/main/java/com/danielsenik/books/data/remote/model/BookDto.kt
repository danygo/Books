package com.danielsenik.books.data.remote.model

import com.google.gson.annotations.SerializedName

data class BookDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String? = null,
    @SerializedName("authors") val authors: List<PersonDto>? = null,
    @SerializedName("subjects") val subjects: List<String>? = null
)