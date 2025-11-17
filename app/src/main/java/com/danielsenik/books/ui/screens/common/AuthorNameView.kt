package com.danielsenik.books.ui.screens.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.danielsenik.books.R

@Composable
fun AuthorNameView(name: String?) {
    val name = name ?: stringResource(R.string.unknown_author)
    Text(
        name,
        style = MaterialTheme.typography.titleMedium
    )
}