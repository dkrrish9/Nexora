package com.example.nexora.features.academics.domain.util

import android.content.Context
import android.os.Environment
import android.widget.Toast
import com.example.nexora.features.academics.domain.model.AttendanceRecord
import com.example.nexora.features.academics.domain.model.AttendanceSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AttendanceCsvGenerator {

    suspend fun generateSemesterReport(
        context: Context,
        subject: String,
        branch: String,
        semester: Int,
        records: List<AttendanceRecord>,
        sessions: List<AttendanceSession>
    ): File? = withContext(Dispatchers.IO) {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Attendance_${branch}_Sem${semester}_${subject.replace(" ", "_")}_$timestamp.csv"
            val file = File(downloadsDir, fileName)

            FileWriter(file).use { writer ->
                val sortedSessions = sessions.sortedBy { it.date }
                val dateHeaders = sortedSessions.joinToString(",") { 
                    SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(it.date)) 
                }
                
                // Write Header
                writer.append("Student ID,Subject,Branch,Semester,Total Classes,Classes Attended,Attendance %,$dateHeaders\n")

                // Write Data
                records.sortedBy { it.studentId }.forEach { record ->
                    val studentId = record.studentId
                    
                    val percentage = if (record.totalClasses > 0) {
                        (record.classesAttended.toFloat() / record.totalClasses * 100).toInt()
                    } else 0
                    
                    val dateStatuses = sortedSessions.joinToString(",") { session ->
                        val isPresent = session.attendance[studentId]
                        if (isPresent == true) "P" else if (isPresent == false) "A" else "-"
                    }
                    
                    writer.append("${studentId},${record.subjectName},${record.branch},${record.semester},${record.totalClasses},${record.classesAttended},$percentage%,$dateStatuses\n")
                }
            }
            
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Saved to Downloads: $fileName", Toast.LENGTH_LONG).show()
            }
            return@withContext file
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
            }
            return@withContext null
        }
    }

    suspend fun generateDailyReport(
        context: Context,
        subject: String,
        branch: String,
        semester: Int,
        dateMillis: Long,
        attendanceMap: Map<String, Boolean>
    ): File? = withContext(Dispatchers.IO) {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(dateMillis))
            val timestamp = SimpleDateFormat("HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Attendance_${branch}_Sem${semester}_${subject.replace(" ", "_")}_${dateStr}_$timestamp.csv"
            val file = File(downloadsDir, fileName)

            FileWriter(file).use { writer ->
                // Write Header
                writer.append("Student ID,Subject,Branch,Semester,Date,Status\n")

                // Write Data
                val dateFormatted = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dateMillis))
                attendanceMap.entries.sortedBy { it.key }.forEach { entry ->
                    val status = if (entry.value) "Present" else "Absent"
                    writer.append("${entry.key},${subject},${branch},${semester},${dateFormatted},${status}\n")
                }
            }
            
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Saved to Downloads: $fileName", Toast.LENGTH_LONG).show()
            }
            return@withContext file
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
            }
            return@withContext null
        }
    }
}
