package com.danielsenik.books.data.remote.model

import com.google.gson.annotations.SerializedName

data class PersonDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("birth_year") val birthYear: Long? = null,
    @SerializedName("death_year") val deathYear: Long? = null
)
