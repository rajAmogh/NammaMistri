package com.example.nammamistri.ui.labor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamistri.NammaMistriApplication
import com.example.nammamistri.data.db.entity.*
import com.example.nammamistri.data.repository.WorkerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class LaborDiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as NammaMistriApplication).database
    private val repository = WorkerRepository(
        db.workerDao(), db.attendanceDao(), db.advanceDao()
    )

    private val _siteId = MutableStateFlow(0L)
    private val _refreshTrigger = MutableStateFlow(0)

    val workers: StateFlow<List<Worker>> = _siteId
        .flatMapLatest { id ->
            if (id > 0) repository.getWorkersForSite(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _summaries = MutableStateFlow<Map<Long, WorkerSummary>>(emptyMap())
    val summaries: StateFlow<Map<Long, WorkerSummary>> = _summaries

    private val _todayAttendance = MutableStateFlow<Map<Long, Boolean>>(emptyMap())
    val todayAttendance: StateFlow<Map<Long, Boolean>> = _todayAttendance

    private val _advances = MutableStateFlow<Map<Long, List<Advance>>>(emptyMap())
    val advances: StateFlow<Map<Long, List<Advance>>> = _advances

    private val todayDate: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    fun setSiteId(siteId: Long) {
        _siteId.value = siteId
    }

    // Refresh summaries when workers list changes
    init {
        viewModelScope.launch {
            combine(workers, _refreshTrigger) { w, _ -> w }.collect { workerList ->
                val newSummaries = mutableMapOf<Long, WorkerSummary>()
                val newAttendance = mutableMapOf<Long, Boolean>()
                workerList.forEach { worker ->
                    newSummaries[worker.id] = repository.getWorkerSummary(worker)
                    val att = repository.getAttendanceForDate(worker.id, todayDate)
                    newAttendance[worker.id] = att?.isPresent == true
                }
                _summaries.value = newSummaries
                _todayAttendance.value = newAttendance
            }
        }
    }

    fun addWorker(name: String, dailyRate: Double) {
        val siteId = _siteId.value
        if (siteId <= 0) return
        viewModelScope.launch {
            repository.insertWorker(Worker(siteId = siteId, name = name, dailyRate = dailyRate))
        }
    }

    fun deleteWorker(worker: Worker) {
        viewModelScope.launch {
            repository.deleteWorker(worker)
        }
    }

    fun toggleAttendance(workerId: Long) {
        viewModelScope.launch {
            val existing = repository.getAttendanceForDate(workerId, todayDate)
            if (existing != null) {
                repository.removeAttendance(workerId, todayDate)
            } else {
                repository.markAttendance(
                    Attendance(workerId = workerId, date = todayDate, isPresent = true)
                )
            }
            _refreshTrigger.value++
        }
    }

    fun addAdvance(workerId: Long, amount: Double, note: String) {
        viewModelScope.launch {
            repository.addAdvance(
                Advance(workerId = workerId, amount = amount, date = todayDate, note = note)
            )
            _refreshTrigger.value++
        }
    }

    fun loadAdvancesForWorker(workerId: Long) {
        viewModelScope.launch {
            repository.getAdvancesForWorker(workerId).collect { list ->
                _advances.value = _advances.value + (workerId to list)
            }
        }
    }
}
