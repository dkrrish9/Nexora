package com.example.nexora.core.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    enum class Format { CSV, EXCEL, PDF }

    fun exportReport(
        context: Context,
        title: String,
        headers: List<String>,
        rows: List<List<String>>,
        format: Format
    ): File? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val sanitizeTitle = title.lowercase().replace(" ", "_")
            val fileName = when (format) {
                Format.CSV -> "${sanitizeTitle}_$timeStamp.csv"
                Format.EXCEL -> "${sanitizeTitle}_$timeStamp.csv" // Excel compatible CSV
                Format.PDF -> "${sanitizeTitle}_$timeStamp.txt" // Clean text document representation
            }

            val exportDir = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }
            val file = File(exportDir, fileName)

            file.bufferedWriter().use { writer ->
                if (format == Format.PDF) {
                    writer.write("====================================================\n")
                    writer.write("          NEXORA ACADEMIC & ADMIN REPORT           \n")
                    writer.write("====================================================\n")
                    writer.write("Report Title : $title\n")
                    writer.write("Generated On : ${SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())}\n")
                    writer.write("----------------------------------------------------\n\n")
                    writer.write(headers.joinToString(" | ") { it.padEnd(15) } + "\n")
                    writer.write("-".repeat(headers.size * 18) + "\n")
                    rows.forEach { row ->
                        writer.write(row.joinToString(" | ") { it.padEnd(15) } + "\n")
                    }
                    writer.write("\n====================================================\n")
                    writer.write("End of Report\n")
                } else {
                    writer.write(headers.joinToString(",") { escapeCsv(it) } + "\n")
                    rows.forEach { row ->
                        writer.write(row.joinToString(",") { escapeCsv(it) } + "\n")
                    }
                }
            }
            file
        } catch (e: Exception) {
            android.util.Log.e("ReportExporter", "Failed to export report", e)
            null
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String = "text/csv") {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Export / Share Report"))
        } catch (e: Exception) {
            android.util.Log.e("ReportExporter", "Failed to share file", e)
        }
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }
}
