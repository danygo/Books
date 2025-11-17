package com.danielsenik.books.ui.screens.booklist

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.danielsenik.books.R
import com.danielsenik.books.domain.model.Book
import com.danielsenik.books.domain.model.Person
import com.danielsenik.books.theme.BooksTheme
import com.danielsenik.books.ui.screens.booklist.model.BookListState
import com.danielsenik.books.ui.screens.booklist.viewmodels.BookListViewModel
import com.danielsenik.books.ui.screens.common.AuthorNameView
import com.danielsenik.books.ui.screens.common.LoadingView

@Composable
fun BookListRoute(
    bookListViewModel: BookListViewModel = hiltViewModel(),
    onItemClick: (Int) -> Unit,
) {
    val state = bookListViewModel.state.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        bookListViewModel.errorEvents.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
    BookListScreen(state, onItemClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    state: BookListState,
    onItemClick: (Int) -> Unit = {}
) {
    Scaffold(topBar = {
        TopAppBar(title = {
            Text(
                text = stringResource(R.string.book_list_screen_title),
                style = MaterialTheme.typography.headlineLarge
            )
        })
    }) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            BookList(state.books, onItemClick)
            if (state.isLoading) {
                LoadingView(
                    modifier = Modifier
                        .align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun BookList(
    books: List<Book>,
    onItemClick: (Int) -> Unit
) {
    LazyColumn() {
        items(books, key = { it.id }) { book ->
            BookListItem(book) {
                onItemClick(book.id)
            }
        }
    }
}

@Composable
fun BookListItem(
    book: Book,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                book.title.orEmpty(),
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            AuthorNameView(book.authors?.firstOrNull()?.name)
        }
    }
}

@Preview
@Composable
fun BookListScreenPreview(
    @PreviewParameter(BookListPreviewParamProvider::class) state: BookListState
) {
    BooksTheme {
        BookListScreen(state = state)
    }
}

private class BookListPreviewParamProvider : PreviewParameterProvider<BookListState> {
    override val values: Sequence<BookListState> =
        sequenceOf(
            BookListState(isLoading = true),
            BookListState(
                books = listOf(
                    Book(
                        84,
                        "Frankenstein; Or, The Modern Prometheus",
                        listOf(Person("Shelley, Mary Wollstonecraft", 1797, 1851)),
                        listOf("Frankenstein's monster (Fictitious character) -- Fiction")
                    )
                )
            )
        )
}