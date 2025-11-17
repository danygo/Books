package com.danielsenik.books.ui.screens.bookdetails.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.domain.usecases.GetBookByIdUseCase
import com.danielsenik.books.domain.usecases.SyncBookByIdUseCase
import com.danielsenik.books.ui.screens.bookdetails.model.BookDetailsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookDetailsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getBookByIdUseCase: GetBookByIdUseCase,
    private val syncBookByIdUseCase: SyncBookByIdUseCase
) : ViewModel() {
    private val bookId: Int = savedStateHandle.get<Int>(BOOK_ID_SAVED_STATE_KEY)!!

    private val _state = MutableStateFlow(BookDetailsState())
    val state: StateFlow<BookDetailsState> = _state

    init {
        getBook(bookId)
        syncBook(bookId)
    }

    private fun syncBook(bookId: Int) {
        viewModelScope.launch {
            //single book syncs are silent just update the db entry with no UI
            syncBookByIdUseCase.invoke(bookId).collect {  }
        }
    }

    fun getBook(bookId: Int) {
        viewModelScope.launch {
            getBookByIdUseCase.invoke(bookId)
                .onEach { result ->
                    when(result) {
                        is Resource.Error -> _state.value = state.value.copy(book = result.data, isLoading = false)
                        is Resource.Loading -> _state.value = state.value.copy(isLoading = true)
                        is Resource.Success -> _state.value = state.value.copy(book = result.data, isLoading = false)
                    }
                }
                .collect { }
        }
    }

    companion object {
        private const val BOOK_ID_SAVED_STATE_KEY = "bookId"
    }
}