package com.example.myapp

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.myapp.data.HealthReport
import com.example.myapp.databinding.ActivityReportDetailBinding
import com.example.myapp.util.HealthAnalyzer
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ReportDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_REPORT_ID = "extra_report_id"
    }

    private lateinit var binding: ActivityReportDetailBinding
    private lateinit var viewModel: HealthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = ViewModelProvider(this)[HealthViewModel::class.java]

        val reportId = intent.getIntExtra(EXTRA_REPORT_ID, -1)
        if (reportId != -1) {
            lifecycleScope.launch {
                viewModel.getReportById(reportId)?.let { displayReport(it) }
            }
        }
    }

    private fun displayReport(report: HealthReport) {
        val fmt = SimpleDateFormat("MMMM dd, yyyy 'at' HH:mm", Locale.getDefault())
        binding.textTimestamp.text = fmt.format(Date(report.timestamp))

        val analysis = HealthAnalyzer.analyze(report)

        val (statusText, bgColor) = when (analysis.overallSeverity) {
            HealthAnalyzer.Severity.CRITICAL -> "⚠ CRITICAL STATUS" to getColor(R.color.status_critical)
            HealthAnalyzer.Severity.CAUTION -> "⚕ NEEDS ATTENTION" to getColor(R.color.status_caution)
            HealthAnalyzer.Severity.NORMAL -> "✓ ALL NORMAL" to getColor(R.color.status_normal)
        }
        binding.textOverallStatus.text = statusText
        binding.textOverallStatus.setBackgroundColor(bgColor)

        showMetric(
            binding.layoutBp, binding.textBpValue, binding.textBpStatus,
            report.bloodPressureSystolic?.let { "${it}/${report.bloodPressureDiastolic} mmHg" },
            analysis.metricStatuses.find { it.name == "Blood Pressure" }
        )
        showMetric(
            binding.layoutHr, binding.textHrValue, binding.textHrStatus,
            report.heartRate?.let { "$it BPM" },
            analysis.metricStatuses.find { it.name == "Heart Rate" }
        )
        showMetric(
            binding.layoutSugar, binding.textSugarValue, binding.textSugarStatus,
            report.bloodSugar?.let { "${it.toInt()} mg/dL" },
            analysis.metricStatuses.find { it.name == "Blood Sugar" }
        )
        showMetric(
            binding.layoutTemp, binding.textTempValue, binding.textTempStatus,
            report.temperature?.let { "${"%.1f".format(it)}°F" },
            analysis.metricStatuses.find { it.name == "Temperature" }
        )
        showMetric(
            binding.layoutSpo2, binding.textSpo2Value, binding.textSpo2Status,
            report.oxygenSaturation?.let { "$it%" },
            analysis.metricStatuses.find { it.name == "Oxygen (SpO₂)" }
        )
        showMetric(
            binding.layoutWeight, binding.textWeightValue, null,
            report.weight?.let { "${"%.1f".format(it)} kg" }, null
        )

        if (report.notes.isNotEmpty()) {
            binding.layoutNotes.visibility = View.VISIBLE
            binding.textNotes.text = report.notes
        } else {
            binding.layoutNotes.visibility = View.GONE
        }

        if (analysis.alerts.isNotEmpty()) {
            binding.cardAlerts.visibility = View.VISIBLE
            binding.textAlerts.text = analysis.alerts.joinToString("\n\n• ", "• ")
        } else {
            binding.cardAlerts.visibility = View.GONE
        }

        binding.textAdvice.text = analysis.advice.joinToString("\n\n• ", "• ")
    }

    private fun showMetric(
        layout: View,
        valueView: TextView,
        statusView: TextView?,
        value: String?,
        status: HealthAnalyzer.MetricStatus?
    ) {
        if (value == null) {
            layout.visibility = View.GONE
            return
        }
        layout.visibility = View.VISIBLE
        valueView.text = value
        if (statusView != null && status != null) {
            val color = when (status.severity) {
                HealthAnalyzer.Severity.CRITICAL -> getColor(R.color.status_critical)
                HealthAnalyzer.Severity.CAUTION -> getColor(R.color.status_caution)
                HealthAnalyzer.Severity.NORMAL -> getColor(R.color.status_normal)
            }
            statusView.text = status.severity.name
            statusView.setTextColor(color)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
