package com.example.nammamistri.data.db.dao

import androidx.room.*
import com.example.nammamistri.data.db.entity.Worker
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    @Query("SELECT * FROM workers WHERE siteId = :siteId ORDER BY name ASC")
    fun getWorkersForSite(siteId: Long): Flow<List<Worker>>

    @Query("SELECT * FROM workers WHERE id = :workerId")
    suspend fun getWorkerById(workerId: Long): Worker?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(worker: Worker): Long

    @Update
    suspend fun update(worker: Worker)

    @Delete
    suspend fun delete(worker: Worker)
}
