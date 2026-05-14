package com.example.nammamistri.ui.rates

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamistri.NammaMistriApplication
import com.example.nammamistri.data.db.entity.MaterialRate
import com.example.nammamistri.data.repository.MaterialRateRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StandardRatesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MaterialRateRepository(
        (application as NammaMistriApplication).database.materialRateDao()
    )

    val rates: StateFlow<List<MaterialRate>> = repository.allRates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addRate(name: String, unit: String, rate: Double) {
        viewModelScope.launch {
            repository.insert(
                MaterialRate(materialName = name, unit = unit, ratePerUnit = rate)
            )
        }
    }

    fun updateRate(materialRate: MaterialRate) {
        viewModelScope.launch {
            repository.update(materialRate.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteRate(materialRate: MaterialRate) {
        viewModelScope.launch {
            repository.delete(materialRate)
        }
    }
}
