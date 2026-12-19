package com.example.recipecomposeapp.data.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase


import com.example.recipecomposeapp.data.database.dao.CategoryDao
import com.example.recipecomposeapp.data.database.entity.CategoryEntity

@Database(
    entities = [CategoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RecipesDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao

    companion object {
        private const val DATABASE_NAME = "recipes_database"

        fun buildDatabase(context: Context): RecipesDatabase =
            Room.databaseBuilder(
                context = context,
                klass = RecipesDatabase::class.java,
                name = DATABASE_NAME
            )
                .fallbackToDestructiveMigration(true)
                .build()
    }
}
