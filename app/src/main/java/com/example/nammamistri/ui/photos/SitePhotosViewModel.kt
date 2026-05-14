package com.example.nammamistri.ui.photos

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamistri.NammaMistriApplication
import com.example.nammamistri.data.db.dao.SitePhotoDao
import com.example.nammamistri.data.db.entity.SitePhoto
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SitePhotosViewModel(application: Application) : AndroidViewModel(application) {
    private val dao: SitePhotoDao = (application as NammaMistriApplication).database.sitePhotoDao()
    private val _siteId = MutableStateFlow(0L)

    val photos: StateFlow<List<SitePhoto>> = _siteId
        .flatMapLatest { id ->
            if (id > 0) dao.getPhotosForSite(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSiteId(siteId: Long) {
        _siteId.value = siteId
    }

    fun addPhoto(filePath: String, description: String = "") {
        val siteId = _siteId.value
        if (siteId <= 0) return
        viewModelScope.launch {
            dao.insert(
                SitePhoto(siteId = siteId, filePath = filePath, description = description)
            )
        }
    }

    fun updateDescription(photo: SitePhoto, description: String) {
        viewModelScope.launch {
            dao.update(photo.copy(description = description))
        }
    }

    fun deletePhoto(photo: SitePhoto) {
        viewModelScope.launch {
            dao.delete(photo)
            // Also try to delete the actual file
            try {
                java.io.File(photo.filePath).delete()
            } catch (_: Exception) { }
        }
    }
}
