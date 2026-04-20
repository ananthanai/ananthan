package com.example.myapp.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface HealthDao {

    @Insert
    suspend fun insert(report: HealthReport): Long

    @Delete
    suspend fun delete(report: HealthReport)

    @Query("SELECT * FROM health_reports ORDER BY timestamp DESC")
    fun getAllReports(): LiveData<List<HealthReport>>

    @Query("SELECT * FROM health_reports ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestReport(): HealthReport?

    @Query("SELECT * FROM health_reports WHERE id = :id")
    suspend fun getReportById(id: Int): HealthReport?
}
