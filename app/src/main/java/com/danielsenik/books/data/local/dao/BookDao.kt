package com.danielsenik.books.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.danielsenik.books.data.local.model.BookAuthorCrossRef
import com.danielsenik.books.data.local.model.BookEntity
import com.danielsenik.books.data.local.model.BookWithAuthors
import com.danielsenik.books.data.local.model.PersonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: PersonEntity): Long

    @Transaction
    @Query("SELECT * FROM books WHERE bookId = :bookId")
    fun getBookWithAuthors(bookId: Int): Flow<BookWithAuthors?>

    @Transaction
    @Query("SELECT * FROM books")
    fun getAllBookWithAuthors(): Flow<List<BookWithAuthors>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(ref: BookAuthorCrossRef)

    @Transaction
    suspend fun insertBookWithAuthors(book: BookEntity, authors: List<PersonEntity>) {
        insertBook(book)
        authors.forEach { insertAuthorWithCrossRef(book.bookId, it) }
    }

    @Transaction
    suspend fun insertAuthorWithCrossRef(bookId: Int, author: PersonEntity) {
        val personId = insertPerson(author)
        insertCrossRef(BookAuthorCrossRef(bookId, personId))
    }
}