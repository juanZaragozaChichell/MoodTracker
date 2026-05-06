package com.example.moodtracker

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parceler
import kotlinx.parcelize.Parcelize
import java.time.LocalDate

@Parcelize
data class MoodEntry(
    val date: LocalDate,
    val happyBeforeReflection: Int = 0,
    val cheerfulBeforeReflection: Int = 0,
    val reflection: String = "",
    val happyAfterReflection: Int = 0,
    val cheerfulAfterReflection: Int = 0,
    val sleepQuality: Int = 50,
    val energyLevel: Int = 50,
    val exercise: Boolean = false,
    val anxietyLevel: Int = 0,
    val weather: String = "Unknown",
    val socialBattery: Int = 0,
    val eventRemarks: String = "",
    val foodRemarks: String = ""
) : Parcelable {

    companion object : Parceler<MoodEntry> {
        override fun MoodEntry.write(parcel: Parcel, flags: Int) {
            parcel.writeString(date.toString())
            parcel.writeInt(happyBeforeReflection)
            parcel.writeInt(cheerfulBeforeReflection)
            parcel.writeString(reflection)
            parcel.writeInt(happyAfterReflection)
            parcel.writeInt(cheerfulAfterReflection)
            parcel.writeInt(sleepQuality)
            parcel.writeInt(energyLevel)
            parcel.writeInt(if (exercise) 1 else 0)
            parcel.writeInt(anxietyLevel)
            parcel.writeString(weather)
            parcel.writeInt(socialBattery)
            parcel.writeString(eventRemarks)
            parcel.writeString(foodRemarks)
        }

        override fun create(parcel: Parcel): MoodEntry {
            val dateStr = parcel.readString() ?: LocalDate.now().toString()
            return MoodEntry(
                date = LocalDate.parse(dateStr),
                happyBeforeReflection = parcel.readInt(),
                cheerfulBeforeReflection = parcel.readInt(),
                reflection = parcel.readString() ?: "",
                happyAfterReflection = parcel.readInt(),
                cheerfulAfterReflection = parcel.readInt(),
                sleepQuality = parcel.readInt(),
                energyLevel = parcel.readInt(),
                exercise = parcel.readInt() == 1,
                anxietyLevel = parcel.readInt(),
                weather = parcel.readString() ?: "Unknown",
                socialBattery = parcel.readInt(),
                eventRemarks = parcel.readString() ?: "",
                foodRemarks = parcel.readString() ?: ""
            )
        }

        fun fromCsvLine(line: String): MoodEntry? {
            return fromCsvColumns(parseCsvColumns(line))
        }

        fun fromCsvColumns(columns: List<String>): MoodEntry? {
            if (columns.size < 3) return null
            return try {
                val date = LocalDate.parse(columns[0])
                val happyLevel = columns[1].toInt()
                val cheerfulLevel = columns[2].toInt()

                if (columns.size >= 11) {
                    val tail = columns.drop(9)
                    val eventRemarks = tail.firstOrNull().orEmpty()
                    val foodRemarks = tail.drop(1).joinToString(",")

                    MoodEntry(
                        date = date,
                        happyBeforeReflection = happyLevel,
                        cheerfulBeforeReflection = cheerfulLevel,
                        happyAfterReflection = happyLevel,
                        cheerfulAfterReflection = cheerfulLevel,
                        sleepQuality = columns[3].toInt(),
                        energyLevel = columns[4].toInt(),
                        exercise = parseBoolean(columns[5]),
                        anxietyLevel = columns[6].toInt(),
                        weather = columns[7],
                        socialBattery = columns[8].toInt(),
                        eventRemarks = eventRemarks,
                        foodRemarks = foodRemarks
                    )
                } else {
                    MoodEntry(
                        date = date,
                        happyBeforeReflection = happyLevel,
                        cheerfulBeforeReflection = cheerfulLevel,
                        happyAfterReflection = happyLevel,
                        cheerfulAfterReflection = cheerfulLevel,
                        eventRemarks = columns.getOrNull(3).orEmpty(),
                        foodRemarks = columns.drop(4).joinToString(",")
                    )
                }
            } catch (e: Exception) {
                null
            }
        }

        fun parseCsvColumns(line: String): List<String> {
            val columns = mutableListOf<String>()
            val current = StringBuilder()
            var inQuotes = false
            var index = 0

            while (index < line.length) {
                val char = line[index]
                when {
                    char == '"' && inQuotes -> {
                        if (index + 1 < line.length && line[index + 1] == '"') {
                            current.append('"')
                            index++
                        } else {
                            inQuotes = false
                        }
                    }
                    char == '"' -> inQuotes = true
                    char == ',' && !inQuotes -> {
                        columns.add(current.toString())
                        current.clear()
                    }
                    else -> current.append(char)
                }
                index++
            }

            columns.add(current.toString())
            return columns
        }

        fun parseCsvRecords(content: String): List<List<String>> {
            val rows = mutableListOf<List<String>>()
            val currentRow = mutableListOf<String>()
            val currentField = StringBuilder()
            var inQuotes = false
            var index = 0

            while (index < content.length) {
                val char = content[index]
                when {
                    char == '"' && inQuotes -> {
                        if (index + 1 < content.length && content[index + 1] == '"') {
                            currentField.append('"')
                            index++
                        } else {
                            inQuotes = false
                        }
                    }
                    char == '"' -> inQuotes = true
                    char == ',' && !inQuotes -> {
                        currentRow.add(currentField.toString())
                        currentField.clear()
                    }
                    char == '\n' && !inQuotes -> {
                        currentRow.add(currentField.toString())
                        rows.add(currentRow.toList())
                        currentRow.clear()
                        currentField.clear()
                    }
                    char == '\r' && !inQuotes -> Unit
                    else -> currentField.append(char)
                }
                index++
            }

            if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
                currentRow.add(currentField.toString())
                rows.add(currentRow.toList())
            }

            return rows
        }

        private fun parseBoolean(value: String): Boolean {
            return value.equals("true", ignoreCase = true) || value == "1"
        }

        fun escapeCsv(text: String): String {
            val escaped = text.replace("\"", "\"\"")
            val requiresQuotes = escaped.any { it == ',' || it == '\n' || it == '\r' || it == '"' }
            return if (requiresQuotes) "\"$escaped\"" else escaped
        }
    }

    fun toLegacyCsvString(): String {
        return listOf(
            date.toString(),
            happyBeforeReflection.toString(),
            cheerfulBeforeReflection.toString(),
            sleepQuality.toString(),
            energyLevel.toString(),
            exercise.toString(),
            anxietyLevel.toString(),
            weather,
            socialBattery.toString(),
            eventRemarks,
            foodRemarks
        ).joinToString(",") { escapeCsv(it) }
    }

    fun happyChange(): Int = happyAfterReflection - happyBeforeReflection

    fun cheerfulChange(): Int = cheerfulAfterReflection - cheerfulBeforeReflection
}
