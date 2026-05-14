package com.example.nammamistri.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "advances",
    foreignKeys = [
        ForeignKey(
            entity = Worker::class,
            parentColumns = ["id"],
            childColumns = ["workerId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Advance(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workerId: Long,
    val amount: Double,
    val date: String, // "yyyy-MM-dd" format
    val note: String = ""
)
