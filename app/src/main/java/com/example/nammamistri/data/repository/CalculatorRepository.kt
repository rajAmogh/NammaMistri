package com.example.nammamistri.data.repository

import com.example.nammamistri.data.db.dao.CalculationDao
import com.example.nammamistri.data.db.entity.Calculation
import kotlinx.coroutines.flow.Flow

class CalculatorRepository(private val calculationDao: CalculationDao) {
    fun getCalculationsForSite(siteId: Long): Flow<List<Calculation>> =
        calculationDao.getCalculationsForSite(siteId)

    suspend fun insert(calculation: Calculation): Long = calculationDao.insert(calculation)
    suspend fun delete(calculation: Calculation) = calculationDao.delete(calculation)
}
