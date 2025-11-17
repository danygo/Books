package com.danielsenik.books.data.local.converters

import androidx.room.TypeConverter

class SubjectListConverter {
    @TypeConverter
    fun fromStringList(list: List<String>?): String =
        list?.joinToString(separator = "||") ?: ""

    @TypeConverter
    fun toStringList(data: String?): List<String> =
        data?.split("||")?.filter { it.isNotBlank() } ?: emptyList()
}