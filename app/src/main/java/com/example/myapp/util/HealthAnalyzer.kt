package com.example.myapp.util

import com.example.myapp.data.HealthReport

object HealthAnalyzer {

    enum class Severity { NORMAL, CAUTION, CRITICAL }

    data class MetricStatus(
        val name: String,
        val value: String,
        val severity: Severity,
        val message: String
    )

    data class HealthAnalysis(
        val overallSeverity: Severity,
        val metricStatuses: List<MetricStatus>,
        val alerts: List<String>,
        val advice: List<String>
    )

    fun analyze(report: HealthReport): HealthAnalysis {
        val statuses = mutableListOf<MetricStatus>()
        val alerts = mutableListOf<String>()
        val advice = mutableListOf<String>()
        var overallSeverity = Severity.NORMAL

        fun updateSeverity(sev: Severity) {
            if (sev.ordinal > overallSeverity.ordinal) overallSeverity = sev
        }

        // Blood Pressure
        if (report.bloodPressureSystolic != null && report.bloodPressureDiastolic != null) {
            val s = report.bloodPressureSystolic
            val d = report.bloodPressureDiastolic
            val (sev, msg, adv) = when {
                s >= 180 || d >= 120 -> Triple(
                    Severity.CRITICAL,
                    "Hypertensive Crisis! BP: $s/$d mmHg",
                    "EMERGENCY: Call emergency services immediately. Hypertensive crisis is life-threatening."
                )
                s >= 140 || d >= 90 -> Triple(
                    Severity.CAUTION,
                    "High Blood Pressure (Stage 2): $s/$d mmHg",
                    "Reduce salt intake, avoid processed foods, exercise 30 min/day. Consult your doctor promptly."
                )
                s in 130..139 || d in 80..89 -> Triple(
                    Severity.CAUTION,
                    "High Blood Pressure (Stage 1): $s/$d mmHg",
                    "Adopt a heart-healthy diet (DASH), reduce sodium, and increase physical activity."
                )
                s in 120..129 && d < 80 -> Triple(
                    Severity.CAUTION,
                    "Elevated Blood Pressure: $s/$d mmHg",
                    "Monitor closely. Reduce stress, limit sodium, and avoid alcohol."
                )
                s < 90 || d < 60 -> Triple(
                    Severity.CAUTION,
                    "Low Blood Pressure (Hypotension): $s/$d mmHg",
                    "Stay well hydrated, eat small frequent meals, avoid prolonged standing. See your doctor."
                )
                else -> Triple(
                    Severity.NORMAL,
                    "Normal: $s/$d mmHg",
                    "Blood pressure is healthy. Maintain a balanced diet and regular exercise."
                )
            }
            statuses.add(MetricStatus("Blood Pressure", "$s/$d mmHg", sev, msg))
            if (sev != Severity.NORMAL) alerts.add(msg)
            advice.add(adv)
            updateSeverity(sev)
        }

        // Heart Rate
        report.heartRate?.let { hr ->
            val (sev, msg, adv) = when {
                hr > 150 -> Triple(
                    Severity.CRITICAL,
                    "Dangerously High Heart Rate: $hr BPM",
                    "EMERGENCY: Seek immediate medical attention. Very rapid heart rate can be life-threatening."
                )
                hr > 100 -> Triple(
                    Severity.CAUTION,
                    "Tachycardia (High Heart Rate): $hr BPM",
                    "Rest and avoid caffeine, stimulants, and stress. Consult a doctor if it persists."
                )
                hr < 40 -> Triple(
                    Severity.CRITICAL,
                    "Dangerously Low Heart Rate: $hr BPM",
                    "EMERGENCY: Seek immediate medical attention. Very low heart rate can be life-threatening."
                )
                hr < 60 -> Triple(
                    Severity.CAUTION,
                    "Bradycardia (Low Heart Rate): $hr BPM",
                    "Low heart rate may be normal for athletes. If you feel dizzy or faint, see a doctor."
                )
                else -> Triple(
                    Severity.NORMAL,
                    "Normal: $hr BPM",
                    "Heart rate is in a healthy range (60-100 BPM). Keep up your healthy routine!"
                )
            }
            statuses.add(MetricStatus("Heart Rate", "$hr BPM", sev, msg))
            if (sev != Severity.NORMAL) alerts.add(msg)
            advice.add(adv)
            updateSeverity(sev)
        }

        // Blood Sugar (fasting values)
        report.bloodSugar?.let { sugar ->
            val sugarInt = sugar.toInt()
            val (sev, msg, adv) = when {
                sugar >= 300f -> Triple(
                    Severity.CRITICAL,
                    "Critically High Blood Sugar: $sugarInt mg/dL",
                    "EMERGENCY: Dangerously high blood sugar. Seek immediate medical care or call emergency services."
                )
                sugar >= 126f -> Triple(
                    Severity.CAUTION,
                    "High Blood Sugar (Diabetic range): $sugarInt mg/dL",
                    "Consult your doctor about diabetes management. Reduce refined carbs and sugars, increase fiber and exercise."
                )
                sugar >= 100f -> Triple(
                    Severity.CAUTION,
                    "Elevated Blood Sugar (Pre-diabetic): $sugarInt mg/dL",
                    "Reduce sugar and refined carbs, increase exercise and fiber intake. Monitor regularly and see your doctor."
                )
                sugar < 54f -> Triple(
                    Severity.CRITICAL,
                    "Severely Low Blood Sugar: $sugarInt mg/dL",
                    "EMERGENCY: Consume fast-acting glucose (juice/candy) immediately and seek medical help."
                )
                sugar < 70f -> Triple(
                    Severity.CAUTION,
                    "Low Blood Sugar (Hypoglycemia): $sugarInt mg/dL",
                    "Consume fast-acting carbohydrates (fruit juice, glucose tablets). Consult your doctor."
                )
                else -> Triple(
                    Severity.NORMAL,
                    "Normal (fasting): $sugarInt mg/dL",
                    "Blood sugar is in a healthy fasting range (70-99 mg/dL). Maintain a balanced diet."
                )
            }
            statuses.add(MetricStatus("Blood Sugar", "$sugarInt mg/dL", sev, msg))
            if (sev != Severity.NORMAL) alerts.add(msg)
            advice.add(adv)
            updateSeverity(sev)
        }

        // Body Temperature (Fahrenheit)
        report.temperature?.let { temp ->
            val tempStr = "%.1f".format(temp)
            val (sev, msg, adv) = when {
                temp >= 104f -> Triple(
                    Severity.CRITICAL,
                    "Dangerously High Fever: ${tempStr}°F",
                    "EMERGENCY: Very high fever. Seek emergency medical attention immediately."
                )
                temp >= 103f -> Triple(
                    Severity.CAUTION,
                    "High Fever: ${tempStr}°F",
                    "Take fever reducers (acetaminophen/ibuprofen), stay hydrated, and see a doctor immediately."
                )
                temp >= 100.4f -> Triple(
                    Severity.CAUTION,
                    "Fever: ${tempStr}°F",
                    "Rest, drink plenty of fluids, take over-the-counter fever reducers. See a doctor if fever persists over 3 days."
                )
                temp < 96f -> Triple(
                    Severity.CAUTION,
                    "Hypothermia Risk: ${tempStr}°F",
                    "Warm up immediately using blankets/warm fluids. Seek medical attention if temperature doesn't improve."
                )
                else -> Triple(
                    Severity.NORMAL,
                    "Normal: ${tempStr}°F",
                    "Body temperature is in the normal range (97–99°F). No concerns."
                )
            }
            statuses.add(MetricStatus("Temperature", "${tempStr}°F", sev, msg))
            if (sev != Severity.NORMAL) alerts.add(msg)
            advice.add(adv)
            updateSeverity(sev)
        }

        // Oxygen Saturation (SpO2)
        report.oxygenSaturation?.let { spo2 ->
            val (sev, msg, adv) = when {
                spo2 < 90 -> Triple(
                    Severity.CRITICAL,
                    "Critically Low Oxygen Saturation: $spo2%",
                    "EMERGENCY: Dangerously low oxygen level. Call emergency services immediately."
                )
                spo2 < 95 -> Triple(
                    Severity.CAUTION,
                    "Low Oxygen Saturation: $spo2%",
                    "Practice deep breathing exercises. Seek urgent medical evaluation for persistently low SpO2."
                )
                else -> Triple(
                    Severity.NORMAL,
                    "Normal: $spo2%",
                    "Oxygen saturation is healthy (≥95%). Keep up good respiratory habits."
                )
            }
            statuses.add(MetricStatus("Oxygen (SpO₂)", "$spo2%", sev, msg))
            if (sev != Severity.NORMAL) alerts.add(msg)
            advice.add(adv)
            updateSeverity(sev)
        }

        // Weight (just record, no threshold analysis without height)
        report.weight?.let { w ->
            statuses.add(MetricStatus("Weight", "${"%.1f".format(w)} kg", Severity.NORMAL, "${"%.1f".format(w)} kg recorded"))
        }

        if (statuses.isEmpty()) {
            advice.add("No health metrics were recorded. Please fill in at least one metric to get personalized health advice.")
        } else if (overallSeverity == Severity.NORMAL) {
            advice.add("All your recorded metrics are within healthy ranges. Keep up the great work and continue your healthy lifestyle!")
        }

        return HealthAnalysis(overallSeverity, statuses, alerts, advice)
    }
}
