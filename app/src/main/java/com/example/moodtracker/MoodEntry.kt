package com.example.moodtracker

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parceler
import kotlinx.parcelize.Parcelize
import java.time.LocalDate

@Parcelize
data class MoodEntry(
    val date: LocalDate,
    val happyLevel: Int,
    val cheerfulLevel: Int,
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
            parcel.writeInt(happyLevel)
            parcel.writeInt(cheerfulLevel)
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
                happyLevel = parcel.readInt(),
                cheerfulLevel = parcel.readInt(),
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
            val parts = line.split(",")
            if (parts.size < 3) return null
            return try {
                if (parts.size >= 11) {
                    // New format
                    MoodEntry(
                        date = LocalDate.parse(parts[0]),
                        happyLevel = parts[1].toInt(),
                        cheerfulLevel = parts[2].toInt(),
                        sleepQuality = parts[3].toInt(),
                        energyLevel = parts[4].toInt(),
                        exercise = parts[5].toBoolean(),
                        anxietyLevel = parts[6].toInt(),
                        weather = parts[7],
                        socialBattery = parts[8].toInt(),
                        eventRemarks = parts[9],
                        foodRemarks = parts[10]
                    )
                } else {
                    // Old format (5 columns)
                    MoodEntry(
                        date = LocalDate.parse(parts[0]),
                        happyLevel = parts[1].toInt(),
                        cheerfulLevel = parts[2].toInt(),
                        eventRemarks = parts.getOrNull(3) ?: "",
                        foodRemarks = parts.getOrNull(4) ?: ""
                    )
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    fun toCsvString(): String {
        return "${date},${happyLevel},${cheerfulLevel},${sleepQuality},${energyLevel},${exercise},${anxietyLevel},${weather},${socialBattery},${escapeCsv(eventRemarks)},${escapeCsv(foodRemarks)}"
    }

    private fun escapeCsv(text: String): String {
        return text.replace(",", ";").replace("\n", " ")
    }
}
