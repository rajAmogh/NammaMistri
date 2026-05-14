package com.example.nammamistri.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "workers",
    foreignKeys = [
        ForeignKey(
            entity = Site::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Worker(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val name: String,
    val dailyRate: Double
)

/** Non-entity data class for computed worker summary */
data class WorkerSummary(
    val worker: Worker,
    val daysPresent: Int,
    val totalAdvances: Double,
    val balanceDue: Double // (daysPresent * dailyRate) - totalAdvances
)
