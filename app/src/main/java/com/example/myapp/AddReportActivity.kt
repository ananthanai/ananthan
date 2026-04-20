package com.example.myapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.myapp.data.HealthReport
import com.example.myapp.databinding.ActivityAddReportBinding
import com.example.myapp.util.NotificationHelper

class AddReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddReportBinding
    private lateinit var viewModel: HealthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = ViewModelProvider(this)[HealthViewModel::class.java]
        binding.buttonSave.setOnClickListener { saveReport() }
    }

    private fun saveReport() {
        val bpSystolic = binding.editBpSystolic.text.toString().trim().toIntOrNull()
        val bpDiastolic = binding.editBpDiastolic.text.toString().trim().toIntOrNull()
        val heartRate = binding.editHeartRate.text.toString().trim().toIntOrNull()
        val bloodSugar = binding.editBloodSugar.text.toString().trim().toFloatOrNull()
        val temperature = binding.editTemperature.text.toString().trim().toFloatOrNull()
        val oxygenSaturation = binding.editOxygenSaturation.text.toString().trim().toIntOrNull()
        val weight = binding.editWeight.text.toString().trim().toFloatOrNull()
        val notes = binding.editNotes.text.toString().trim()

        if (bpSystolic == null && heartRate == null && bloodSugar == null &&
            temperature == null && oxygenSaturation == null && weight == null
        ) {
            Toast.makeText(this, "Please enter at least one health metric", Toast.LENGTH_SHORT).show()
            return
        }

        if ((bpSystolic == null) != (bpDiastolic == null)) {
            Toast.makeText(this, "Enter both systolic and diastolic blood pressure values", Toast.LENGTH_SHORT).show()
            return
        }

        val report = HealthReport(
            bloodPressureSystolic = bpSystolic,
            bloodPressureDiastolic = bpDiastolic,
            heartRate = heartRate,
            bloodSugar = bloodSugar,
            temperature = temperature,
            oxygenSaturation = oxygenSaturation,
            weight = weight,
            notes = notes
        )

        viewModel.insertReport(report)
        sendNotificationIfNeeded(report)
        Toast.makeText(this, "Health report saved!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun sendNotificationIfNeeded(report: HealthReport) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100
            )
            return
        }
        NotificationHelper.notifyIfNeeded(this, report)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
