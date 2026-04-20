package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.myapp.data.HealthReport
import com.example.myapp.databinding.ActivityMainBinding
import com.example.myapp.util.HealthAnalyzer
import com.example.myapp.util.NotificationHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: HealthViewModel

    private val dateFmt = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        NotificationHelper.createNotificationChannels(this)
        viewModel = ViewModelProvider(this)[HealthViewModel::class.java]

        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        viewModel.allReports.observe(this) { reports ->
            binding.textReportCount.text = "Total Records: ${reports.size}"
            if (reports.isEmpty()) {
                showEmptyState()
            } else {
                showLatestReport(reports.first())
            }
        }
    }

    private fun showEmptyState() {
        binding.textStatusValue.text = "No Data"
        binding.textStatusValue.setTextColor(getColor(R.color.text_secondary))
        binding.textLastUpdated.text = "Tap the + button to record your first health report."
        binding.cardLatest.setCardBackgroundColor(getColor(R.color.card_normal))
        binding.layoutMetrics.visibility = View.GONE
        binding.textTapHint.visibility = View.VISIBLE
    }

    private fun showLatestReport(report: HealthReport) {
        val analysis = HealthAnalyzer.analyze(report)
        binding.textLastUpdated.text = "Last updated: ${dateFmt.format(Date(report.timestamp))}"
        binding.layoutMetrics.visibility = View.VISIBLE
        binding.textTapHint.visibility = View.GONE

        val (statusText, textColor, cardColor) = when (analysis.overallSeverity) {
            HealthAnalyzer.Severity.CRITICAL -> Triple(
                "CRITICAL", getColor(R.color.status_critical), getColor(R.color.card_critical)
            )
            HealthAnalyzer.Severity.CAUTION -> Triple(
                "NEEDS ATTENTION", getColor(R.color.status_caution), getColor(R.color.card_caution)
            )
            HealthAnalyzer.Severity.NORMAL -> Triple(
                "ALL NORMAL", getColor(R.color.status_normal), getColor(R.color.card_normal)
            )
        }
        binding.textStatusValue.text = statusText
        binding.textStatusValue.setTextColor(textColor)
        binding.cardLatest.setCardBackgroundColor(cardColor)

        binding.textBp.text = if (report.bloodPressureSystolic != null)
            "${report.bloodPressureSystolic}/${report.bloodPressureDiastolic} mmHg" else "—"
        binding.textHr.text = if (report.heartRate != null) "${report.heartRate} BPM" else "—"
        binding.textSugar.text = if (report.bloodSugar != null) "${report.bloodSugar.toInt()} mg/dL" else "—"
        binding.textTemp.text = if (report.temperature != null) "${"%.1f".format(report.temperature)}°F" else "—"
        binding.textSpo2.text = if (report.oxygenSaturation != null) "${report.oxygenSaturation}%" else "—"
        binding.textWeight.text = if (report.weight != null) "${"%.1f".format(report.weight)} kg" else "—"
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddReportActivity::class.java))
        }

        binding.buttonHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        binding.cardLatest.setOnClickListener {
            lifecycleScope.launch {
                viewModel.getLatestReport()?.let { report ->
                    startActivity(
                        Intent(this@MainActivity, ReportDetailActivity::class.java).apply {
                            putExtra(ReportDetailActivity.EXTRA_REPORT_ID, report.id)
                        }
                    )
                }
            }
        }
    }
}
