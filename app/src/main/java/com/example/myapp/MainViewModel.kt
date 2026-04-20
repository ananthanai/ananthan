package com.example.myapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.myapp.data.HealthDatabase
import com.example.myapp.data.HealthReport
import com.example.myapp.repository.HealthRepository
import kotlinx.coroutines.launch

class HealthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HealthRepository
    val allReports: LiveData<List<HealthReport>>

    init {
        val dao = HealthDatabase.getDatabase(application).healthDao()
        repository = HealthRepository(dao)
        allReports = repository.allReports
    }

    fun insertReport(report: HealthReport) {
        viewModelScope.launch {
            repository.insert(report)
        }
    }

    fun deleteReport(report: HealthReport) {
        viewModelScope.launch {
            repository.delete(report)
        }
    }

    suspend fun getLatestReport(): HealthReport? = repository.getLatestReport()

    suspend fun getReportById(id: Int): HealthReport? = repository.getReportById(id)
}
