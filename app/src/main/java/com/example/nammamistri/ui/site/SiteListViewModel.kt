package com.example.nammamistri.ui.site

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamistri.NammaMistriApplication
import com.example.nammamistri.data.db.entity.Site
import com.example.nammamistri.data.repository.SiteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SiteListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SiteRepository(
        (application as NammaMistriApplication).database.siteDao()
    )

    val sites: StateFlow<List<Site>> = repository.allSites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSite(name: String, address: String) {
        viewModelScope.launch {
            repository.insert(Site(name = name, address = address))
        }
    }

    fun deleteSite(site: Site) {
        viewModelScope.launch {
            repository.delete(site)
        }
    }
}
