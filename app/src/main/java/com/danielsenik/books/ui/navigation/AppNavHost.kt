package com.danielsenik.books.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.danielsenik.books.ui.screens.bookdetails.BookDetailsRoute
import com.danielsenik.books.ui.screens.booklist.BookListRoute

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = NavigationRoutes.BooksRoute
    ) {
        //BOOK LIST SCREEN
        composable<NavigationRoutes.BooksRoute> {
            BookListRoute(
                onItemClick = { id ->
                    navController.navigate(NavigationRoutes.BookDetailsRoute(id))
                }
            )
        }

        //BOOK DETAILS SCREEN
        composable<NavigationRoutes.BookDetailsRoute> { route ->
            BookDetailsRoute()
        }
    }
}
