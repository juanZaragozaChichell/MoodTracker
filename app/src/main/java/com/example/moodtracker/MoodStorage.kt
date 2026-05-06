package com.example.moodtracker

import android.content.Context
import java.io.File
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object MoodStorage {
    private const val LEGACY_FILE_NAME = "mood_tracker.csv"
    private const val OBJECTIVE_FILE_NAME = "objective_metrics.csv"
    private const val BEFORE_MOOD_FILE_NAME = "mood_before_reflection.csv"
    private const val REFLECTION_FILE_NAME = "daily_reflections.csv"
    private const val AFTER_MOOD_FILE_NAME = "mood_after_reflection.csv"
    private const val MERGED_EXPORT_FILE_NAME = "mood_entries_merged.csv"

    private const val LEGACY_CSV_HEADER = "Date,Happy_Level,Cheerful_Level,Sleep_Quality,Energy_Level,Exercise,Anxiety_Level,Weather,Social_Battery,Event_Remarks,Food_Remarks"
    private const val OBJECTIVE_CSV_HEADER = "Date,Sleep_Quality,Energy_Level,Exercise,Anxiety_Level,Weather,Social_Battery,Event_Remarks,Food_Remarks"
    private const val MOOD_CSV_HEADER = "Date,Happy_Level,Cheerful_Level"
    private const val REFLECTION_CSV_HEADER = "Date,Reflection"

    private data class ObjectiveMetrics(
        val sleepQuality: Int = 50,
        val energyLevel: Int = 50,
        val exercise: Boolean = false,
        val anxietyLevel: Int = 0,
        val weather: String = "Unknown",
        val socialBattery: Int = 0,
        val eventRemarks: String = "",
        val foodRemarks: String = ""
    )

    private data class MoodSnapshot(
        val happyLevel: Int = 0,
        val cheerfulLevel: Int = 0
    )

    fun getCsvFile(context: Context): File {
        return File(context.filesDir, LEGACY_FILE_NAME)
    }

    fun getExportFiles(context: Context): List<File> {
        return listOf(
            File(context.filesDir, OBJECTIVE_FILE_NAME),
            File(context.filesDir, BEFORE_MOOD_FILE_NAME),
            File(context.filesDir, REFLECTION_FILE_NAME),
            File(context.filesDir, AFTER_MOOD_FILE_NAME)
        ).filter { it.exists() }
    }

    fun createExportZip(context: Context): File? {
        val entries = getAllEntries(context).sortedBy { it.date }
        if (entries.isEmpty()) return null

        writeEntries(context, entries)

        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) {
            exportDir.mkdirs()
        }

        val zipFile = File(exportDir, "mood_tracker_export.zip")
        ZipOutputStream(zipFile.outputStream().buffered()).use { zip ->
            getExportFiles(context).forEach { file ->
                zip.putNextEntry(ZipEntry(file.name))
                file.inputStream().use { input -> input.copyTo(zip) }
                zip.closeEntry()
            }

            zip.putNextEntry(ZipEntry(MERGED_EXPORT_FILE_NAME))
            zip.write(buildMergedCsv(entries).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }

        return zipFile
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
        val objectiveByDate = readRows(context, OBJECTIVE_FILE_NAME)
            .mapNotNull { parseObjectiveRow(it) }
            .toMap()
        val beforeByDate = readRows(context, BEFORE_MOOD_FILE_NAME)
            .mapNotNull { parseMoodRow(it) }
            .toMap()
        val reflectionByDate = readRows(context, REFLECTION_FILE_NAME)
            .mapNotNull { parseReflectionRow(it) }
            .toMap()
        val afterByDate = readRows(context, AFTER_MOOD_FILE_NAME)
            .mapNotNull { parseMoodRow(it) }
            .toMap()

        val dates = (objectiveByDate.keys + beforeByDate.keys + reflectionByDate.keys + afterByDate.keys).toSortedSet()
        if (dates.isEmpty()) {
            val legacyEntries = getLegacyEntries(context)
            if (legacyEntries.isNotEmpty()) {
                writeEntries(context, legacyEntries)
            }
            return legacyEntries
        }

        return dates.map { date ->
            val objective = objectiveByDate[date] ?: ObjectiveMetrics()
            val before = beforeByDate[date] ?: MoodSnapshot()
            val after = afterByDate[date] ?: before

            MoodEntry(
                date = date,
                happyBeforeReflection = before.happyLevel,
                cheerfulBeforeReflection = before.cheerfulLevel,
                reflection = reflectionByDate[date].orEmpty(),
                happyAfterReflection = after.happyLevel,
                cheerfulAfterReflection = after.cheerfulLevel,
                sleepQuality = objective.sleepQuality,
                energyLevel = objective.energyLevel,
                exercise = objective.exercise,
                anxietyLevel = objective.anxietyLevel,
                weather = objective.weather,
                socialBattery = objective.socialBattery,
                eventRemarks = objective.eventRemarks,
                foodRemarks = objective.foodRemarks
            )
        }
    }

    private fun getLegacyEntries(context: Context): List<MoodEntry> {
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
            file.bufferedWriter().use { out ->
                out.write(LEGACY_CSV_HEADER)
                out.newLine()
                entries.sortedBy { it.date }.forEach {
                    out.write(it.toLegacyCsvString())
                    out.newLine()
                }
            }
        }

        return entries.sortedBy { it.date }
    }

    private fun writeEntries(context: Context, entries: List<MoodEntry>) {
        val sortedEntries = entries.sortedBy { it.date }

        writeCsvFile(context, OBJECTIVE_FILE_NAME, OBJECTIVE_CSV_HEADER, sortedEntries) { entry ->
            listOf(
                entry.date.toString(),
                entry.sleepQuality.toString(),
                entry.energyLevel.toString(),
                entry.exercise.toString(),
                entry.anxietyLevel.toString(),
                entry.weather,
                entry.socialBattery.toString(),
                entry.eventRemarks,
                entry.foodRemarks
            )
        }

        writeCsvFile(context, BEFORE_MOOD_FILE_NAME, MOOD_CSV_HEADER, sortedEntries) { entry ->
            listOf(
                entry.date.toString(),
                entry.happyBeforeReflection.toString(),
                entry.cheerfulBeforeReflection.toString()
            )
        }

        writeCsvFile(context, REFLECTION_FILE_NAME, REFLECTION_CSV_HEADER, sortedEntries) { entry ->
            listOf(entry.date.toString(), entry.reflection)
        }

        writeCsvFile(context, AFTER_MOOD_FILE_NAME, MOOD_CSV_HEADER, sortedEntries) { entry ->
            listOf(
                entry.date.toString(),
                entry.happyAfterReflection.toString(),
                entry.cheerfulAfterReflection.toString()
            )
        }
    }

    private fun writeCsvFile(
        context: Context,
        fileName: String,
        header: String,
        entries: List<MoodEntry>,
        rowValues: (MoodEntry) -> List<String>
    ) {
        File(context.filesDir, fileName).bufferedWriter().use { out ->
            out.write(header)
            out.newLine()
            entries.forEach { entry ->
                out.write(rowValues(entry).joinToString(",") { MoodEntry.escapeCsv(it) })
                out.newLine()
            }
        }
    }

    private fun buildMergedCsv(entries: List<MoodEntry>): String {
        val rows = mutableListOf<String>()
        rows.add("Date,Sleep_Quality,Energy_Level,Exercise,Anxiety_Level,Weather,Social_Battery,Event_Remarks,Food_Remarks,Happy_Before,Cheerful_Before,Reflection,Happy_After,Cheerful_After,Happy_Change,Cheerful_Change")

        entries.sortedBy { it.date }.forEach { entry ->
            rows.add(
                listOf(
                    entry.date.toString(),
                    entry.sleepQuality.toString(),
                    entry.energyLevel.toString(),
                    entry.exercise.toString(),
                    entry.anxietyLevel.toString(),
                    entry.weather,
                    entry.socialBattery.toString(),
                    entry.eventRemarks,
                    entry.foodRemarks,
                    entry.happyBeforeReflection.toString(),
                    entry.cheerfulBeforeReflection.toString(),
                    entry.reflection,
                    entry.happyAfterReflection.toString(),
                    entry.cheerfulAfterReflection.toString(),
                    entry.happyChange().toString(),
                    entry.cheerfulChange().toString()
                ).joinToString(",") { MoodEntry.escapeCsv(it) }
            )
        }

        return rows.joinToString("\n", postfix = "\n")
    }

    private fun readRows(context: Context, fileName: String): List<List<String>> {
        val file = File(context.filesDir, fileName)
        if (!file.exists()) return emptyList()

        val content = file.readText()
        if (content.isBlank()) return emptyList()

        val rows = MoodEntry.parseCsvRecords(content)
        if (rows.isEmpty()) return emptyList()

        val firstCell = rows.first().firstOrNull().orEmpty().removePrefix("\uFEFF")
        return if (firstCell == "Date") rows.drop(1) else rows
    }

    private fun parseObjectiveRow(columns: List<String>): Pair<LocalDate, ObjectiveMetrics>? {
        if (columns.size < 7) return null
        return try {
            val date = LocalDate.parse(columns[0])
            date to ObjectiveMetrics(
                sleepQuality = columns[1].toInt(),
                energyLevel = columns[2].toInt(),
                exercise = parseBoolean(columns[3]),
                anxietyLevel = columns[4].toInt(),
                weather = columns[5],
                socialBattery = columns[6].toInt(),
                eventRemarks = columns.getOrNull(7).orEmpty(),
                foodRemarks = columns.drop(8).joinToString(",")
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun parseMoodRow(columns: List<String>): Pair<LocalDate, MoodSnapshot>? {
        if (columns.size < 3) return null
        return try {
            LocalDate.parse(columns[0]) to MoodSnapshot(
                happyLevel = columns[1].toInt(),
                cheerfulLevel = columns[2].toInt()
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun parseReflectionRow(columns: List<String>): Pair<LocalDate, String>? {
        if (columns.size < 2) return null
        return try {
            LocalDate.parse(columns[0]) to columns.drop(1).joinToString(",")
        } catch (e: Exception) {
            null
        }
    }

    private fun parseBoolean(value: String): Boolean {
        return value.equals("true", ignoreCase = true) || value == "1"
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
