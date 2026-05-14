package com.example.nammamistri.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.nammamistri.data.db.dao.*
import com.example.nammamistri.data.db.entity.*

@Database(
    entities = [
        Site::class,
        Calculation::class,
        Worker::class,
        Attendance::class,
        Advance::class,
        SitePhoto::class,
        MaterialRate::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NammaMistriDatabase : RoomDatabase() {
    abstract fun siteDao(): SiteDao
    abstract fun calculationDao(): CalculationDao
    abstract fun workerDao(): WorkerDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun advanceDao(): AdvanceDao
    abstract fun sitePhotoDao(): SitePhotoDao
    abstract fun materialRateDao(): MaterialRateDao

    companion object {
        @Volatile
        private var INSTANCE: NammaMistriDatabase? = null

        fun getInstance(context: Context): NammaMistriDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NammaMistriDatabase::class.java,
                    "namma_mistri_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
