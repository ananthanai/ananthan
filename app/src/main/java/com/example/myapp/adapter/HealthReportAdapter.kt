package com.example.myapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.data.HealthReport
import com.example.myapp.databinding.ItemHealthReportBinding
import com.example.myapp.util.HealthAnalyzer
import java.text.SimpleDateFormat
import java.util.*

class HealthReportAdapter(
    private val onItemClick: (HealthReport) -> Unit,
    private val onDeleteClick: (HealthReport) -> Unit
) : ListAdapter<HealthReport, HealthReportAdapter.ViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<HealthReport>() {
            override fun areItemsTheSame(old: HealthReport, new: HealthReport) = old.id == new.id
            override fun areContentsTheSame(old: HealthReport, new: HealthReport) = old == new
        }
        private val DATE_FORMAT = SimpleDateFormat("MMM dd, yyyy  HH:mm", Locale.getDefault())
    }

    inner class ViewHolder(private val binding: ItemHealthReportBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(report: HealthReport) {
            val analysis = HealthAnalyzer.analyze(report)

            binding.textDate.text = DATE_FORMAT.format(Date(report.timestamp))

            val summary = buildString {
                report.bloodPressureSystolic?.let { append("BP:${it}/${report.bloodPressureDiastolic}  ") }
                report.heartRate?.let { append("HR:${it}  ") }
                report.bloodSugar?.let { append("Sugar:${it.toInt()}  ") }
                report.oxygenSaturation?.let { append("SpO₂:${it}%  ") }
                report.temperature?.let { append("Temp:${"%.1f".format(it)}°F") }
            }.trim()
            binding.textSummary.text = summary.ifEmpty { "Weight / Notes only" }

            val (statusText, color) = when (analysis.overallSeverity) {
                HealthAnalyzer.Severity.CRITICAL -> "CRITICAL" to 0xFFD32F2F.toInt()
                HealthAnalyzer.Severity.CAUTION -> "CAUTION" to 0xFFF57F17.toInt()
                HealthAnalyzer.Severity.NORMAL -> "NORMAL" to 0xFF388E3C.toInt()
            }
            binding.textStatus.text = statusText
            binding.textStatus.setTextColor(color)

            binding.root.setOnClickListener { onItemClick(report) }
            binding.buttonDelete.setOnClickListener { onDeleteClick(report) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemHealthReportBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))
}
