package com.example.nammamistri.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "site_photos",
    foreignKeys = [
        ForeignKey(
            entity = Site::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SitePhoto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val filePath: String,
    val description: String = "",
    val capturedAt: Long = System.currentTimeMillis()
)
