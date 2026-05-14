package com.example.nammamistri.data.db.dao

import androidx.room.*
import com.example.nammamistri.data.db.entity.SitePhoto
import kotlinx.coroutines.flow.Flow

@Dao
interface SitePhotoDao {
    @Query("SELECT * FROM site_photos WHERE siteId = :siteId ORDER BY capturedAt DESC")
    fun getPhotosForSite(siteId: Long): Flow<List<SitePhoto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: SitePhoto): Long

    @Update
    suspend fun update(photo: SitePhoto)

    @Delete
    suspend fun delete(photo: SitePhoto)
}
