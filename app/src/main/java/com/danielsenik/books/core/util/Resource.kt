package com.danielsenik.books.core.util

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Loading<T>(val data: T? = null) : Resource<T>()
    data class Error<T>(val data: T? = null, val error: Throwable) : Resource<T>()
}