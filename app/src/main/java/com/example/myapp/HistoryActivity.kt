package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp.adapter.HealthReportAdapter
import com.example.myapp.data.HealthReport
import com.example.myapp.databinding.ActivityHistoryBinding

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var viewModel: HealthViewModel
    private lateinit var adapter: HealthReportAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = ViewModelProvider(this)[HealthViewModel::class.java]

        adapter = HealthReportAdapter(
            onItemClick = { report -> openDetail(report) },
            onDeleteClick = { report -> confirmDelete(report) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        viewModel.allReports.observe(this) { reports ->
            adapter.submitList(reports)
            binding.textEmpty.visibility = if (reports.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun openDetail(report: HealthReport) {
        startActivity(
            Intent(this, ReportDetailActivity::class.java).apply {
                putExtra(ReportDetailActivity.EXTRA_REPORT_ID, report.id)
            }
        )
    }

    private fun confirmDelete(report: HealthReport) {
        AlertDialog.Builder(this)
            .setTitle("Delete Report")
            .setMessage("Delete this health report? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteReport(report) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
