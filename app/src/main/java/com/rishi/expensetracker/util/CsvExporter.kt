package com.rishi.expensetracker.util

import android.content.Context
import android.net.Uri
import com.rishi.expensetracker.domain.model.ExpenseItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

object CsvExporter {

    fun buildCsvContent(
        expenses: List<ExpenseItem>,
        currencySymbol: String
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Category,Amount ($currencySymbol),Amount (Paise),Note,Created At")
        for (item in expenses) {
            val dateStr = DateUtils.formatIsoDate(item.dateEpochDay)
            val category = escapeCsv(item.categoryName)
            val rupeesFormatted = MoneyFormatter.paiseToRawInput(item.amountPaise)
                .ifEmpty { "0.00" }
                .let { raw ->
                    if (raw.contains(".")) raw else "$raw.00"
                }
            val note = escapeCsv(item.note)
            val createdAt = DateUtils.formatTimestampForCsv(item.createdAt)
            sb.appendLine("$dateStr,$category,$rupeesFormatted,${item.amountPaise},$note,$createdAt")
        }
        return sb.toString()
    }

    suspend fun writeCsvToUri(
        context: Context,
        uri: Uri,
        expenses: List<ExpenseItem>,
        currencySymbol: String
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val content = buildCsvContent(expenses, currencySymbol)
            val outputStream = context.contentResolver.openOutputStream(uri)
                ?: error("Unable to open output stream for selected file")
            outputStream.use { stream ->
                OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                    writer.write(content)
                    writer.flush()
                }
            }
            expenses.size
        }
    }

    private fun escapeCsv(value: String): String {
        val sanitized = value.replace("\r", " ").replace("\n", " ")
        return if (sanitized.contains(",") || sanitized.contains("\"")) {
            "\"${sanitized.replace("\"", "\"\"")}\""
        } else {
            sanitized
        }
    }
}
