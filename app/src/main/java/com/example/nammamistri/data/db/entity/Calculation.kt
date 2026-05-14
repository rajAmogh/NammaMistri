package com.example.nammamistri.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "calculations",
    foreignKeys = [
        ForeignKey(
            entity = Site::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Calculation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val label: String = "",
    val lengthFt: Double,
    val heightFt: Double,
    val wallThicknessInches: Double, // 4.5, 9, or 13.5
    val bricks: Int,
    val cementBags: Double,
    val sandCft: Double,
    val createdAt: Long = System.currentTimeMillis()
)
