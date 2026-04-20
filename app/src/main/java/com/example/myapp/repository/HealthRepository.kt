package com.example.myapp.repository

import androidx.lifecycle.LiveData
import com.example.myapp.data.HealthDao
import com.example.myapp.data.HealthReport

class HealthRepository(private val dao: HealthDao) {

    val allReports: LiveData<List<HealthReport>> = dao.getAllReports()

    suspend fun insert(report: HealthReport): Long = dao.insert(report)

    suspend fun delete(report: HealthReport) = dao.delete(report)

    suspend fun getLatestReport(): HealthReport? = dao.getLatestReport()

    suspend fun getReportById(id: Int): HealthReport? = dao.getReportById(id)
}
