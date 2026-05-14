package com.example.nammamistri.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "material_rates")
data class MaterialRate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val materialName: String,
    val unit: String, // e.g., "per brick", "per bag", "per cft"
    val ratePerUnit: Double,
    val updatedAt: Long = System.currentTimeMillis()
)
