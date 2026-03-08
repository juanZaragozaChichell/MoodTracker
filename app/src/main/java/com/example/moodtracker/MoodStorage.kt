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
        
        val lines = file.readLines()
        if (lines.isEmpty()) return emptyList()

        // Check for header presence and migrate if necessary
        if (!lines[0].startsWith("Date")) {
            val entries = lines.mapNotNull { MoodEntry.fromCsvLine(it) }
            writeEntries(context, entries) // This will write the header and entries
            return entries
        }

        // Skip header and parse entries
        return lines.drop(1).mapNotNull { MoodEntry.fromCsvLine(it) }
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
        val all = getAllEntries(context)
        return all.takeLast(count)
    }
}
