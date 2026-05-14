package com.example.nammamistri.data.db.dao

import androidx.room.*
import com.example.nammamistri.data.db.entity.Calculation
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculations WHERE siteId = :siteId ORDER BY createdAt DESC")
    fun getCalculationsForSite(siteId: Long): Flow<List<Calculation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(calculation: Calculation): Long

    @Delete
    suspend fun delete(calculation: Calculation)

    @Query("DELETE FROM calculations WHERE siteId = :siteId")
    suspend fun deleteAllForSite(siteId: Long)
}
