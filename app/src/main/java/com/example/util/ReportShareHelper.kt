package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.EmployeeCondition
import com.example.data.HazardReport
import com.example.data.HealthStatus
import com.example.data.K3Defaults
import com.example.data.RiskLevel
import com.example.data.SafetyNotification
import com.example.data.formatK3Timestamp

data class ForwardReportPayload(
    val title: String,
    val subtitle: String,
    val messageBody: String,
    val isEmergencyPriority: Boolean,
    val wasJustSubmitted: Boolean = false
)

object ReportShareHelper {

    fun hazardPayload(report: HazardReport, wasJustSubmitted: Boolean = false): ForwardReportPayload {
        val isUrgent = report.riskLevelEnum == RiskLevel.KRITIS || report.riskLevelEnum == RiskLevel.TINGGI
        val lines = buildString {
            appendLine("*LAPORAN SUMBER BAHAYA K3 QM-GP*")
            appendLine("${K3Defaults.COMPANY} • ${K3Defaults.DEPARTMENT}")
            appendLine("────────────────────")
            appendLine("Judul: ${report.title}")
            appendLine("Tingkat Risiko: ${report.riskLevelEnum.label.uppercase()} (Skor ${report.riskScore})")
            appendLine("Status: ${report.statusEnum.label}")
            appendLine("Kategori: ${report.categoryEnum.label}")
            appendLine("Zona Kerja: ${report.locationZone}")
            appendLine("Titik Spesifik: ${report.specificSpot}")
            appendLine("Pelapor: ${report.reporterName} (${report.reporterNik})")
            appendLine("Waktu: ${formatK3Timestamp(report.createdAt)}")
            appendLine()
            appendLine("Deskripsi:")
            appendLine(report.description)
            if (report.controlMeasure.isNotBlank()) {
                appendLine()
                appendLine("Mitigasi / Pengendalian:")
                appendLine(report.controlMeasure)
            }
            if (report.hasPhotoEvidence) {
                appendLine()
                appendLine("Bukti Foto: Tersedia (lampirkan saat mengirim jika diperlukan)")
            }
            appendLine("────────────────────")
            append("Dikirim melalui aplikasi K3 QM-GP")
        }
        return ForwardReportPayload(
            title = report.title,
            subtitle = "${report.riskLevelEnum.label} • ${report.locationZone}",
            messageBody = lines,
            isEmergencyPriority = isUrgent,
            wasJustSubmitted = wasJustSubmitted
        )
    }

    fun conditionPayload(report: EmployeeCondition, wasJustSubmitted: Boolean = false): ForwardReportPayload {
        val isUrgent = report.healthStatusEnum == HealthStatus.INSIDEN_MEDIS ||
            report.healthStatusEnum == HealthStatus.TIDAK_FIT
        val lines = buildString {
            appendLine("*LAPORAN KONDISI KARYAWAN K3 QM-GP*")
            appendLine("${K3Defaults.COMPANY} • ${K3Defaults.DEPARTMENT}")
            appendLine("────────────────────")
            appendLine("Nama: ${report.employeeName} (${report.employeeNik})")
            appendLine("Status Kesehatan: ${report.healthStatusEnum.label.uppercase()}")
            appendLine("Status Tindak Lanjut: ${report.statusEnum.label}")
            appendLine("Zona Kerja: ${report.locationZone}")
            appendLine("Shift: ${report.shiftEnum.label}")
            appendLine("Tingkat Kelelahan: ${report.fatigueLevel}/5")
            appendLine("Kepatuhan APD: ${if (report.apdCompliant) "Lengkap" else "TIDAK LENGKAP"}")
            appendLine("Waktu: ${formatK3Timestamp(report.createdAt)}")
            if (report.symptoms.isNotBlank()) {
                appendLine()
                appendLine("Keluhan / Gejala:")
                appendLine(report.symptoms)
            }
            if (report.actionTaken.isNotBlank()) {
                appendLine()
                appendLine("Tindakan yang Diambil:")
                appendLine(report.actionTaken)
            }
            appendLine("────────────────────")
            append("Dikirim melalui aplikasi K3 QM-GP")
        }
        return ForwardReportPayload(
            title = "${report.employeeName} (${report.healthStatusEnum.label})",
            subtitle = "${report.locationZone} • ${report.shiftEnum.label}",
            messageBody = lines,
            isEmergencyPriority = isUrgent,
            wasJustSubmitted = wasJustSubmitted
        )
    }

    fun notificationPayload(notification: SafetyNotification): ForwardReportPayload {
        val isUrgent = notification.severityEnum.name == "KRITIS"
        val lines = buildString {
            appendLine("*PERINGATAN K3 QM-GP (${notification.severityEnum.label.uppercase()})*")
            appendLine("${K3Defaults.COMPANY} • ${K3Defaults.DEPARTMENT}")
            appendLine("────────────────────")
            appendLine(notification.title)
            appendLine(notification.message)
            appendLine("Zona: ${notification.locationZone}")
            appendLine("Sumber: ${notification.sourceTypeEnum.label}")
            appendLine("Waktu: ${formatK3Timestamp(notification.createdAt)}")
            appendLine("────────────────────")
            append("Dikirim melalui aplikasi K3 QM-GP")
        }
        return ForwardReportPayload(
            title = notification.title,
            subtitle = "${notification.severityEnum.label} • ${notification.locationZone}",
            messageBody = lines,
            isEmergencyPriority = isUrgent,
            wasJustSubmitted = false
        )
    }

    fun toWhatsAppNumber(phoneDisplay: String): String {
        val digits = phoneDisplay.replace(Regex("[^0-9]"), "")
        return when {
            digits.startsWith("62") -> digits
            digits.startsWith("0") -> "62${digits.drop(1)}"
            else -> digits
        }
    }

    fun sendToWhatsAppContact(context: Context, phoneDisplay: String, message: String): Boolean {
        val waNumber = toWhatsAppNumber(phoneDisplay)
        val uri = Uri.parse("https://wa.me/$waNumber?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            shareViaChooser(context, "Kirim Laporan K3", message)
            false
        }
    }

    fun sendToWhatsAppPicker(context: Context, message: String) {
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(waIntent)
        } catch (_: ActivityNotFoundException) {
            shareViaChooser(context, "Bagikan Laporan K3", message)
        }
    }

    fun shareViaChooser(context: Context, chooserTitle: String, message: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            // No share target available on device
        }
    }

    fun dialPhone(context: Context, phoneDisplay: String) {
        val clean = phoneDisplay.replace(Regex("[^0-9+]"), "")
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // No dialer app installed
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
