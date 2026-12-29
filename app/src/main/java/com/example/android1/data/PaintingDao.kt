
package com.example.android1.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PaintingDao {

    @Query("SELECT * FROM paintings ORDER BY id ASC")
    fun observeAll(): Flow<List<PaintingEntity>>

    @Query("SELECT * FROM paintings ORDER BY id ASC")
    suspend fun getAll(): List<PaintingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(paintings: List<PaintingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(painting: PaintingEntity)

    @Query("DELETE FROM paintings")
    suspend fun deleteAll()

    @Query("DELETE FROM paintings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun replaceAll(paintings: List<PaintingEntity>) {
        deleteAll()
        insertAll(paintings)
    }
}
