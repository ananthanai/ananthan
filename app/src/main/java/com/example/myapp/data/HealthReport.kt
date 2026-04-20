package com.example.myapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_reports")
data class HealthReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val bloodPressureSystolic: Int? = null,   // mmHg
    val bloodPressureDiastolic: Int? = null,   // mmHg
    val heartRate: Int? = null,                // BPM
    val bloodSugar: Float? = null,             // mg/dL (fasting)
    val temperature: Float? = null,            // degrees Fahrenheit
    val oxygenSaturation: Int? = null,         // SpO2 %
    val weight: Float? = null,                 // kg
    val notes: String = ""
)
