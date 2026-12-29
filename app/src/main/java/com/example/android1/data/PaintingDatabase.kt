
package com.example.android1.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PaintingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PaintingDatabase : RoomDatabase() {

    abstract fun paintingDao(): PaintingDao

    companion object {
        @Volatile
        private var INSTANCE: PaintingDatabase? = null

        fun getDatabase(context: Context): PaintingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PaintingDatabase::class.java,
                    "painting_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
