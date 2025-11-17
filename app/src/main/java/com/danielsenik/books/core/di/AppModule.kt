package com.danielsenik.books.core.di

import com.danielsenik.books.data.local.dao.BookDao
import com.danielsenik.books.data.remote.BooksService
import com.danielsenik.books.data.repository.BooksRepositoryImpl
import com.danielsenik.books.domain.repository.BooksRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
class AppModule {
    @Provides
    fun provideBooksRepository(booksService: BooksService, bookDao: BookDao): BooksRepository {
        return BooksRepositoryImpl(booksService, bookDao)
    }
}