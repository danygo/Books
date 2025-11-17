package com.danielsenik.books.ui.screens.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag

@Composable
fun ErrorView(message: String) {
    Text(
        "Error: $message",
        style = MaterialTheme.typography.headlineMedium,
        color = Color.Red,
        modifier = Modifier.testTag("ErrorMessage")
    )
}