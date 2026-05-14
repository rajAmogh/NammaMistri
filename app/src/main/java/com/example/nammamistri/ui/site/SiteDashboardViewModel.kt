package com.example.nammamistri.ui.site

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamistri.NammaMistriApplication
import com.example.nammamistri.data.db.entity.Site
import com.example.nammamistri.data.repository.SiteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SiteDashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SiteRepository(
        (application as NammaMistriApplication).database.siteDao()
    )

    private val _site = MutableStateFlow<Site?>(null)
    val site: StateFlow<Site?> = _site

    fun loadSite(siteId: Long) {
        viewModelScope.launch {
            _site.value = repository.getSiteById(siteId)
        }
    }
}
