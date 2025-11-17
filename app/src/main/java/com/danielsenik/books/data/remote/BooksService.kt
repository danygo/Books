package com.danielsenik.books.data.remote

import com.danielsenik.books.data.remote.model.BookDto
import com.danielsenik.books.data.remote.model.BooksResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.logging.HttpLoggingInterceptor.Level
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface BooksService {
    @GET("books")
    suspend fun getBooks(
        @Query("page") page: Int = 1
    ): Response<BooksResponse>

    @GET("books/{ids}")
    suspend fun getBookById(
        @Path("ids") id: Int
    ): Response<BookDto>

    companion object {
        const val BASE_URL = "https://gutendex.com/"

        fun getInstance(): BooksService {
            val logger = HttpLoggingInterceptor()
                .setLevel(Level.BODY)

            //put a long timeout because the API is very slow sometimes
            val client = OkHttpClient.Builder()
                .addInterceptor(logger)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(BooksService::class.java)
        }
    }
}