package com.danielsenik.books.data

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.danielsenik.books.data.local.AppDatabase
import com.danielsenik.books.data.local.dao.BookDao
import com.danielsenik.books.data.local.model.BookAuthorCrossRef
import com.danielsenik.books.data.local.model.BookEntity
import com.danielsenik.books.data.local.model.BookWithAuthors
import com.danielsenik.books.data.local.model.PersonEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: AppDatabase
    private lateinit var dao: BookDao

    //entities
    private val sampleBookEntity = BookEntity(
        bookId = 1,
        title = "Sample Book",
        subjects = emptyList()
    )

    private val samplePersonEntity = PersonEntity(
        personId = 1,
        name = "Sample Person",
        birthYear = 1915,
        deathYear = 1990
    )

    private val sampleBookWithAuthorsEntity = BookWithAuthors(
        book = sampleBookEntity,
        authors = listOf(samplePersonEntity)
    )

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries() // Only for tests
            .build()

        dao = database.bookDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertBookAndRetrieveIt() = runBlocking {
        dao.insertBook(sampleBookEntity)

        val result = dao.getBookWithAuthors(sampleBookEntity.bookId).first()

        Assert.assertNotNull(result)
        Assert.assertEquals(sampleBookEntity.bookId, result!!.book.bookId)
    }

    @Test
    fun insertPersonAndRetrieveId() = runBlocking {
        val id = dao.insertPerson(samplePersonEntity)

        Assert.assertTrue(id > 0)
    }

    @Test
    fun insertCrossRefLinksBookAndAuthor() = runBlocking {
        dao.insertBook(sampleBookEntity)
        val personId = dao.insertPerson(samplePersonEntity)

        dao.insertCrossRef(BookAuthorCrossRef(sampleBookEntity.bookId, personId))

        val result = dao.getBookWithAuthors(sampleBookEntity.bookId).first()

        Assert.assertEquals(1, result!!.authors.size)
        Assert.assertEquals("Sample Person", result.authors.first().name)
    }

    @Test
    fun insertBookWithAuthorsCreatesLinkCorrectly() = runBlocking {
        dao.insertBookWithAuthors(sampleBookEntity, listOf(samplePersonEntity))

        val result = dao.getBookWithAuthors(sampleBookEntity.bookId).first()

        Assert.assertNotNull(result)
        Assert.assertEquals(1, result!!.authors.size)
        Assert.assertEquals("Sample Person", result.authors.first().name)
    }

    @Test
    fun getAllBooksWithAuthorsReturnsCorrectList() = runBlocking {
        dao.insertBookWithAuthors(sampleBookEntity, listOf(samplePersonEntity))

        val list = dao.getAllBookWithAuthors().first()

        Assert.assertEquals(1, list.size)
        Assert.assertEquals("Sample Book", list.first().book.title)
        Assert.assertEquals(1, list.first().authors.size)
    }

    @Test
    fun insertAuthorWithCrossRefCreatesBothAuthorAndCrossRef() = runBlocking {
        dao.insertBook(sampleBookEntity)

        dao.insertAuthorWithCrossRef(sampleBookEntity.bookId, samplePersonEntity)

        val result = dao.getBookWithAuthors(sampleBookEntity.bookId).first()

        Assert.assertEquals(1, result!!.authors.size)
        Assert.assertEquals("Sample Person", result.authors.first().name)
    }
}