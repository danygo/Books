package com.danielsenik.books.ui.screens.bookdetails

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.model.Person
import com.danielsenik.books.theme.BooksTheme
import com.danielsenik.books.ui.screens.bookdetails.model.BookDetailsState
import com.danielsenik.books.ui.screens.bookdetails.viewmodels.BookDetailsViewModel
import com.danielsenik.books.ui.screens.common.AuthorLivedThroughYearsView
import com.danielsenik.books.ui.screens.common.AuthorNameView
import com.danielsenik.books.ui.screens.common.BookSubjectList
import com.danielsenik.books.ui.screens.common.ErrorView
import com.danielsenik.books.ui.screens.common.LoadingView

@Composable
fun BookDetailsRoute(
    bookDetailsViewModel: BookDetailsViewModel = hiltViewModel()
) {
    val state = bookDetailsViewModel.state.collectAsStateWithLifecycle().value
    BookDetailsScreen(state)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    state: BookDetailsState
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (state.book != null) {
            BookDetails(state.book)
        } else {
            ErrorView("Book not found")
        }

        if (state.isLoading) {
            LoadingView(
                modifier = Modifier
                    .align(Alignment.Center)
            )
        }
    }
}

@Composable
fun BookDetails(
    book: Book
) {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            book.title.orEmpty(),
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        val author = book.authors?.firstOrNull()
        AuthorNameView(author?.name)
        Spacer(modifier = Modifier.height(16.dp))
        AuthorLivedThroughYearsView(author)
        Spacer(modifier = Modifier.height(16.dp))
        val subjects = book.subjects.orEmpty()
        BookSubjectList(subjects)
    }
}

@Preview(showBackground = true)
@Composable
fun BookDetailsScreenPreview(
    @PreviewParameter(BookDetailsPreviewParamProvider::class) state: BookDetailsState
) {
    BooksTheme {
        BookDetailsScreen(state = state)
    }
}

private class BookDetailsPreviewParamProvider : PreviewParameterProvider<BookDetailsState> {
    override val values: Sequence<BookDetailsState> =
        sequenceOf(
            BookDetailsState(
                Book(
                    84,
                    "Frankenstein; Or, The Modern Prometheus",
                    listOf(Person("Shelley, Mary Wollstonecraft", 1797, 1851)),
                    listOf("Frankenstein's monster (Fictitious character) -- Fiction")
                )
            ),
            BookDetailsState(book = null)
        )
}
