package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NCode::class], version = 1, exportSchema = false)
abstract class NCodeDatabase : RoomDatabase() {
    abstract fun nCodeDao(): NCodeDao

    companion object {
        @Volatile
        private var INSTANCE: NCodeDatabase? = null

        fun getDatabase(context: Context): NCodeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NCodeDatabase::class.java,
                    "n_code_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
