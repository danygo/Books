package com.danielsenik.books.ui.screens.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.danielsenik.books.domain.model.Person

@Composable
fun AuthorLivedThroughYearsView(author: Person?) {
    if (author == null) return
    val birthYear = author.birthYear
    val deathYear = author.deathYear
    var liveThrough = "$birthYear"
    if (deathYear != null) liveThrough += " - $deathYear"
    Text(
        liveThrough,
        style = MaterialTheme.typography.bodyMedium
    )
}