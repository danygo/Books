package com.danielsenik.books.ui.navigation

import kotlinx.serialization.Serializable

object NavigationRoutes {
    @Serializable
    object BooksRoute

    @Serializable
    data class BookDetailsRoute(
        val bookId: Int
    )
}