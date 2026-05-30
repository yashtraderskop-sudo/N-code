package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NCodeDao {
    @Query("SELECT * FROM n_codes ORDER BY timestamp DESC")
    fun getAllNCodes(): Flow<List<NCode>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNCode(nCode: NCode)

    @Query("DELETE FROM n_codes WHERE id = :id")
    suspend fun deleteNCodeById(id: Int)

    @Query("DELETE FROM n_codes")
    suspend fun clearAllNCodes()
}
