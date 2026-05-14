package com.example.nammamistri.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sites")
data class Site(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)
