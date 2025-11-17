package com.danielsenik.books.ui.screens.booklist.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danielsenik.books.core.util.Resource
import com.danielsenik.books.domain.usecases.GetAllBooksUseCase
import com.danielsenik.books.ui.screens.booklist.model.BookListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookListViewModel @Inject constructor(
    private val getAllBooksUseCase: GetAllBooksUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(BookListState())
    val state: StateFlow<BookListState> = _state

    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents = _errorEvents.asSharedFlow()

    init {
        getBooks()
    }

    fun getBooks() {
        viewModelScope.launch {
            getAllBooksUseCase.invoke()
                .onEach { result ->
                    when (result) {
                        is Resource.Error -> {
                            _state.value = state.value.copy(
                                books = result.data ?: emptyList(),
                                isLoading = false
                            )
                            _errorEvents.emit(result.error.message.orEmpty())
                        }

                        is Resource.Loading -> _state.value = state.value.copy(
                            books = result.data ?: emptyList(),
                            isLoading = true
                        )

                        is Resource.Success -> _state.value = state.value.copy(
                            books = result.data,
                            isLoading = false
                        )
                    }
                }
                .collect { }
        }
    }
}