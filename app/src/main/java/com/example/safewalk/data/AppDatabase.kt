package com.example.safewalk.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// the database now has two tables, so the version is 2
@Database(entities = [Contact::class, Walk::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun contactDao(): ContactDao
    abstract fun walkDao(): WalkDao

    companion object {
        // only one database object should exist in the whole app
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // this tells Room how to change version 1 into version 2
        // the new walks table is added and the saved contacts stay safe
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS walks (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "destination TEXT NOT NULL, " +
                            "startTime INTEGER NOT NULL, " +
                            "endTime INTEGER NOT NULL, " +
                            "result TEXT NOT NULL)"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "safewalk_database"
                ).addMigrations(MIGRATION_1_2).build()
                INSTANCE = db
                db
            }
        }
    }
}