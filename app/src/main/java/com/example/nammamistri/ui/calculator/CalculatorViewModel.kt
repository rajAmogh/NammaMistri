package com.example.nammamistri.ui.calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamistri.NammaMistriApplication
import com.example.nammamistri.data.db.entity.Calculation
import com.example.nammamistri.data.repository.CalculatorRepository
import com.example.nammamistri.util.MaterialCalculations
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CalculatorRepository(
        (application as NammaMistriApplication).database.calculationDao()
    )

    private var _siteId = MutableStateFlow(0L)

    val savedCalculations: StateFlow<List<Calculation>> = _siteId
        .flatMapLatest { id ->
            if (id > 0) repository.getCalculationsForSite(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Input state
    var lengthText = MutableStateFlow("")
    var heightText = MutableStateFlow("")
    var thicknessOption = MutableStateFlow(9.0) // default 9 inch

    // Result state
    private val _result = MutableStateFlow<MaterialCalculations.CalculationResult?>(null)
    val result: StateFlow<MaterialCalculations.CalculationResult?> = _result

    fun setSiteId(siteId: Long) {
        _siteId.value = siteId
    }

    fun calculate() {
        val length = lengthText.value.toDoubleOrNull() ?: return
        val height = heightText.value.toDoubleOrNull() ?: return
        val thickness = thicknessOption.value

        _result.value = MaterialCalculations.calculate(length, height, thickness)
    }

    fun saveCalculation(label: String) {
        val res = _result.value ?: return
        val siteId = _siteId.value
        if (siteId <= 0) return

        viewModelScope.launch {
            repository.insert(
                Calculation(
                    siteId = siteId,
                    label = label,
                    lengthFt = lengthText.value.toDoubleOrNull() ?: 0.0,
                    heightFt = heightText.value.toDoubleOrNull() ?: 0.0,
                    wallThicknessInches = thicknessOption.value,
                    bricks = res.brickCount,
                    cementBags = res.cementBags,
                    sandCft = res.sandCft
                )
            )
        }
    }

    fun deleteCalculation(calculation: Calculation) {
        viewModelScope.launch {
            repository.delete(calculation)
        }
    }

    fun clearResult() {
        _result.value = null
    }
}
