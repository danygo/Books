package com.danielsenik.books.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.danielsenik.books.data.local.converters.SubjectListConverter
import com.danielsenik.books.data.local.dao.BookDao
import com.danielsenik.books.data.local.model.BookAuthorCrossRef
import com.danielsenik.books.data.local.model.BookEntity
import com.danielsenik.books.data.local.model.PersonEntity

@Database(
    entities = [
        BookEntity::class,
        PersonEntity::class,
        BookAuthorCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(SubjectListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao

    companion object {
        const val DB_NAME = "db"

        fun getInstance(context: Context): AppDatabase {
            return Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}