package com.danielsenik.books.ui.screens.common

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@Composable
fun LoadingView(modifier: Modifier) {
    CircularProgressIndicator(
        modifier = modifier.testTag("LoadingIndicator")
    )
}