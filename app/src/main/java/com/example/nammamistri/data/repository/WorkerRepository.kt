package com.example.nammamistri.data.repository

import com.example.nammamistri.data.db.dao.AdvanceDao
import com.example.nammamistri.data.db.dao.AttendanceDao
import com.example.nammamistri.data.db.dao.WorkerDao
import com.example.nammamistri.data.db.entity.*
import kotlinx.coroutines.flow.Flow

class WorkerRepository(
    private val workerDao: WorkerDao,
    private val attendanceDao: AttendanceDao,
    private val advanceDao: AdvanceDao
) {
    fun getWorkersForSite(siteId: Long): Flow<List<Worker>> =
        workerDao.getWorkersForSite(siteId)

    suspend fun insertWorker(worker: Worker): Long = workerDao.insert(worker)
    suspend fun updateWorker(worker: Worker) = workerDao.update(worker)
    suspend fun deleteWorker(worker: Worker) = workerDao.delete(worker)

    // Attendance
    fun getAttendanceForWorker(workerId: Long): Flow<List<Attendance>> =
        attendanceDao.getAttendanceForWorker(workerId)

    suspend fun getAttendanceForDate(workerId: Long, date: String): Attendance? =
        attendanceDao.getAttendanceForDate(workerId, date)

    suspend fun getDaysPresentCount(workerId: Long): Int =
        attendanceDao.getDaysPresentCount(workerId)

    suspend fun markAttendance(attendance: Attendance): Long =
        attendanceDao.insert(attendance)

    suspend fun removeAttendance(workerId: Long, date: String) =
        attendanceDao.deleteForDate(workerId, date)

    // Advances
    fun getAdvancesForWorker(workerId: Long): Flow<List<Advance>> =
        advanceDao.getAdvancesForWorker(workerId)

    suspend fun getTotalAdvances(workerId: Long): Double =
        advanceDao.getTotalAdvances(workerId)

    suspend fun addAdvance(advance: Advance): Long =
        advanceDao.insert(advance)

    suspend fun deleteAdvance(advance: Advance) =
        advanceDao.delete(advance)

    // Summary computation
    suspend fun getWorkerSummary(worker: Worker): WorkerSummary {
        val daysPresent = getDaysPresentCount(worker.id)
        val totalAdvances = getTotalAdvances(worker.id)
        val earned = daysPresent * worker.dailyRate
        return WorkerSummary(
            worker = worker,
            daysPresent = daysPresent,
            totalAdvances = totalAdvances,
            balanceDue = earned - totalAdvances
        )
    }
}
