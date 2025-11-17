package com.danielsenik.books.core.di

import com.danielsenik.books.data.remote.BooksService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class NetworkModule {
    @Singleton
    @Provides
    fun provideBooksService(): BooksService {
        return BooksService.getInstance()
    }
}