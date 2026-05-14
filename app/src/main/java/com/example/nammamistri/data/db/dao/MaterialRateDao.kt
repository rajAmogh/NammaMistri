package com.example.nammamistri.data.db.dao

import androidx.room.*
import com.example.nammamistri.data.db.entity.MaterialRate
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialRateDao {
    @Query("SELECT * FROM material_rates ORDER BY materialName ASC")
    fun getAllRates(): Flow<List<MaterialRate>>

    @Query("SELECT * FROM material_rates WHERE materialName = :name LIMIT 1")
    suspend fun getRateByName(name: String): MaterialRate?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rate: MaterialRate): Long

    @Update
    suspend fun update(rate: MaterialRate)

    @Delete
    suspend fun delete(rate: MaterialRate)
}
