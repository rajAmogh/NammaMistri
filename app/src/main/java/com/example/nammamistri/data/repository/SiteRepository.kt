package com.example.nammamistri.data.repository

import com.example.nammamistri.data.db.dao.SiteDao
import com.example.nammamistri.data.db.entity.Site
import kotlinx.coroutines.flow.Flow

class SiteRepository(private val siteDao: SiteDao) {
    val allSites: Flow<List<Site>> = siteDao.getAllSites()

    suspend fun getSiteById(siteId: Long): Site? = siteDao.getSiteById(siteId)
    suspend fun insert(site: Site): Long = siteDao.insert(site)
    suspend fun update(site: Site) = siteDao.update(site)
    suspend fun delete(site: Site) = siteDao.delete(site)
}
