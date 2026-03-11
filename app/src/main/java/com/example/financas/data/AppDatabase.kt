package com.example.financas.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.financas.data.dao.AppDao
import com.example.financas.data.entity.FixedExpense
import com.example.financas.data.entity.Income
import com.example.financas.data.entity.ProcessedMonth
import com.example.financas.data.entity.VariableExpense

@Database(
    entities = [
        FixedExpense::class,
        VariableExpense::class,
        Income::class,
        ProcessedMonth::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "financas_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
