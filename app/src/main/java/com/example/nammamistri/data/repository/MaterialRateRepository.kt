package com.example.nammamistri.data.repository

import com.example.nammamistri.data.db.dao.MaterialRateDao
import com.example.nammamistri.data.db.entity.MaterialRate
import kotlinx.coroutines.flow.Flow

class MaterialRateRepository(private val materialRateDao: MaterialRateDao) {
    val allRates: Flow<List<MaterialRate>> = materialRateDao.getAllRates()

    suspend fun getRateByName(name: String): MaterialRate? = materialRateDao.getRateByName(name)
    suspend fun insert(rate: MaterialRate): Long = materialRateDao.insert(rate)
    suspend fun update(rate: MaterialRate) = materialRateDao.update(rate)
    suspend fun delete(rate: MaterialRate) = materialRateDao.delete(rate)
}
