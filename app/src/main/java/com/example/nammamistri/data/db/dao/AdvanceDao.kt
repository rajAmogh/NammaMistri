package com.example.nammamistri.data.db.dao

import androidx.room.*
import com.example.nammamistri.data.db.entity.Advance
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvanceDao {
    @Query("SELECT * FROM advances WHERE workerId = :workerId ORDER BY date DESC")
    fun getAdvancesForWorker(workerId: Long): Flow<List<Advance>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM advances WHERE workerId = :workerId")
    suspend fun getTotalAdvances(workerId: Long): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(advance: Advance): Long

    @Delete
    suspend fun delete(advance: Advance)
}
