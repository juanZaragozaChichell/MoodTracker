package com.example.moodtracker

import android.content.Context
import java.io.File
import java.time.LocalDate

object MoodStorage {
    private const val FILE_NAME = "mood_tracker.csv"
    private const val CSV_HEADER = "Date,Happy_Level,Cheerful_Level,Sleep_Quality,Energy_Level,Exercise,Anxiety_Level,Weather,Social_Battery,Event_Remarks,Food_Remarks"

    fun getCsvFile(context: Context): File {
        return File(context.filesDir, FILE_NAME)
    }

    fun saveEntry(context: Context, entry: MoodEntry) {
        val entries = getAllEntries(context).toMutableList()
        val index = entries.indexOfFirst { it.date == entry.date }
        if (index != -1) {
            entries[index] = entry
        } else {
            entries.add(entry)
        }
        writeEntries(context, entries)
    }

    fun getAllEntries(context: Context): List<MoodEntry> {
        val file = getCsvFile(context)
        if (!file.exists()) return emptyList()

        val content = file.readText()
        if (content.isBlank()) return emptyList()

        val rows = MoodEntry.parseCsvRecords(content)
        if (rows.isEmpty()) return emptyList()

        val firstCell = rows.first().firstOrNull().orEmpty().removePrefix("\uFEFF")
        val hasHeader = firstCell == "Date"
        val dataRows = if (hasHeader) rows.drop(1) else rows
        val entries = dataRows.mapNotNull { MoodEntry.fromCsvColumns(it) }

        if (!hasHeader) {
            // Migrate legacy files by adding a header and normalized formatting.
            writeEntries(context, entries)
        }

        return entries
    }

    private fun writeEntries(context: Context, entries: List<MoodEntry>) {
        val file = getCsvFile(context)
        file.bufferedWriter().use { out ->
            out.write(CSV_HEADER)
            out.newLine()
            entries.sortedBy { it.date }.forEach {
                out.write(it.toCsvString())
                out.newLine()
            }
        }
    }

    fun hasEntry(context: Context, date: LocalDate): Boolean {
        return getAllEntries(context).any { it.date == date }
    }

    fun getRecentEntries(context: Context, count: Int): List<MoodEntry> {
        if (count <= 0) return emptyList()
        val all = getAllEntries(context)
        return all.takeLast(count)
    }
}
