package com.eyeq.app.core.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.eyeq.app.core.database.TestSessionEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {
    private const val HEADER = "id,activity_id,activity_name,score,max_score,accuracy_percent,duration_ms,correct_count,incorrect_count,difficulty,details,completed_at"

    fun escapeCsv(value: String): String {
        val needsQuoting = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuoting) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    fun buildCsv(sessions: List<TestSessionEntity>): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val sb = StringBuilder()
        sb.appendLine(HEADER)
        sessions.forEach { s ->
            val dateStr = fmt.format(Date(s.completedAtMillis))
            sb.appendLine(
                listOf(
                    s.id.toString(),
                    escapeCsv(s.activityId),
                    escapeCsv(s.activityName),
                    s.score.toString(),
                    s.maxScore.toString(),
                    s.accuracyPercent.toString(),
                    s.durationMillis.toString(),
                    s.correctCount.toString(),
                    s.incorrectCount.toString(),
                    escapeCsv(s.difficulty),
                    escapeCsv(s.details),
                    escapeCsv(dateStr)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun writeCsvToCache(context: Context, sessions: List<TestSessionEntity>): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "eyeq_history_${System.currentTimeMillis()}.csv")
        file.writeText(buildCsv(sessions), Charsets.UTF_8)
        return file
    }

    fun createShareIntent(context: Context, csvFile: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            csvFile
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "EyeQ Test & Game History")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
