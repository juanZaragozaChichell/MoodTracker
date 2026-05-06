package com.example.moodtracker

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class MoodViewModel(application: Application) : AndroidViewModel(application) {

    private val _entryStep = MutableStateFlow(0)
    val entryStep: StateFlow<Int> = _entryStep.asStateFlow()

    private val _happyBeforeReflection = MutableStateFlow(0)
    val happyBeforeReflection: StateFlow<Int> = _happyBeforeReflection.asStateFlow()

    private val _cheerfulBeforeReflection = MutableStateFlow(0)
    val cheerfulBeforeReflection: StateFlow<Int> = _cheerfulBeforeReflection.asStateFlow()

    private val _reflection = MutableStateFlow("")
    val reflection: StateFlow<String> = _reflection.asStateFlow()

    private val _happyAfterReflection = MutableStateFlow(0)
    val happyAfterReflection: StateFlow<Int> = _happyAfterReflection.asStateFlow()

    private val _cheerfulAfterReflection = MutableStateFlow(0)
    val cheerfulAfterReflection: StateFlow<Int> = _cheerfulAfterReflection.asStateFlow()

    private val _sleepQuality = MutableStateFlow(50)
    val sleepQuality: StateFlow<Int> = _sleepQuality.asStateFlow()

    private val _energyLevel = MutableStateFlow(50)
    val energyLevel: StateFlow<Int> = _energyLevel.asStateFlow()

    private val _exercise = MutableStateFlow(false)
    val exercise: StateFlow<Boolean> = _exercise.asStateFlow()

    private val _anxietyLevel = MutableStateFlow(0)
    val anxietyLevel: StateFlow<Int> = _anxietyLevel.asStateFlow()

    private val _weather = MutableStateFlow("☀️ Sunny")
    val weather: StateFlow<String> = _weather.asStateFlow()

    private val _socialBattery = MutableStateFlow(0)
    val socialBattery: StateFlow<Int> = _socialBattery.asStateFlow()

    private val _eventRemarks = MutableStateFlow("")
    val eventRemarks: StateFlow<String> = _eventRemarks.asStateFlow()

    private val _foodRemarks = MutableStateFlow("")
    val foodRemarks: StateFlow<String> = _foodRemarks.asStateFlow()

    private val _showCatchUpDialog = MutableStateFlow(false)
    val showCatchUpDialog: StateFlow<Boolean> = _showCatchUpDialog.asStateFlow()

    private val _currentDate = MutableStateFlow(LocalDate.now())
    val currentDate: StateFlow<LocalDate> = _currentDate.asStateFlow()

    init {
        checkCatchUp()
        MoodReminderScheduler.scheduleDailyReminder(getApplication())
    }

    private fun checkCatchUp() {
        val yesterday = LocalDate.now().minusDays(1)
        if (!MoodStorage.hasEntry(getApplication(), yesterday)) {
            _showCatchUpDialog.value = true
        }
    }

    fun onHappyBeforeReflectionChange(level: Int) { _happyBeforeReflection.value = level }
    fun onCheerfulBeforeReflectionChange(level: Int) { _cheerfulBeforeReflection.value = level }
    fun onReflectionChange(value: String) { _reflection.value = value.take(280) }
    fun onHappyAfterReflectionChange(level: Int) { _happyAfterReflection.value = level }
    fun onCheerfulAfterReflectionChange(level: Int) { _cheerfulAfterReflection.value = level }
    fun onSleepQualityChange(value: Int) { _sleepQuality.value = value }
    fun onEnergyLevelChange(value: Int) { _energyLevel.value = value }
    fun onExerciseChange(value: Boolean) { _exercise.value = value }
    fun onAnxietyLevelChange(value: Int) { _anxietyLevel.value = value }
    fun onWeatherChange(value: String) { _weather.value = value }
    fun onSocialBatteryChange(value: Int) { _socialBattery.value = value }
    fun onEventRemarksChange(remarks: String) { _eventRemarks.value = remarks }
    fun onFoodRemarksChange(remarks: String) { _foodRemarks.value = remarks }

    fun nextEntryStep() {
        _entryStep.value = (_entryStep.value + 1).coerceAtMost(3)
    }

    fun previousEntryStep() {
        _entryStep.value = (_entryStep.value - 1).coerceAtLeast(0)
    }

    fun saveEntry() {
        viewModelScope.launch {
            val entry = MoodEntry(
                date = _currentDate.value,
                happyBeforeReflection = _happyBeforeReflection.value,
                cheerfulBeforeReflection = _cheerfulBeforeReflection.value,
                reflection = _reflection.value,
                happyAfterReflection = _happyAfterReflection.value,
                cheerfulAfterReflection = _cheerfulAfterReflection.value,
                sleepQuality = _sleepQuality.value,
                energyLevel = _energyLevel.value,
                exercise = _exercise.value,
                anxietyLevel = _anxietyLevel.value,
                weather = _weather.value,
                socialBattery = _socialBattery.value,
                eventRemarks = _eventRemarks.value,
                foodRemarks = _foodRemarks.value
            )
            MoodStorage.saveEntry(getApplication(), entry)
            _showCatchUpDialog.value = false
            _currentDate.value = LocalDate.now()
            resetInputs()
        }
    }

    fun prepareCatchUp() {
        _currentDate.value = LocalDate.now().minusDays(1)
        _showCatchUpDialog.value = false
    }

    fun skipCatchUp() {
        _showCatchUpDialog.value = false
    }

    private fun resetInputs() {
        _entryStep.value = 0
        _happyBeforeReflection.value = 0
        _cheerfulBeforeReflection.value = 0
        _reflection.value = ""
        _happyAfterReflection.value = 0
        _cheerfulAfterReflection.value = 0
        _sleepQuality.value = 50
        _energyLevel.value = 50
        _exercise.value = false
        _anxietyLevel.value = 0
        _weather.value = "☀️ Sunny"
        _socialBattery.value = 0
        _eventRemarks.value = ""
        _foodRemarks.value = ""
    }

    fun shareBackup(context: Context, chooserTitle: String) {
        val file = MoodStorage.createExportZip(context) ?: return
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "com.example.moodtracker.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun getAllEntries(): List<MoodEntry> {
        return MoodStorage.getAllEntries(getApplication()).sortedBy { it.date }
    }

    fun getEntriesForLastDays(n: Int): List<MoodEntry> {
        return MoodStorage.getRecentEntries(getApplication(), n)
    }

    fun getEntriesInDateRange(startDate: LocalDate, endDate: LocalDate): List<MoodEntry> {
        return MoodStorage.getAllEntries(getApplication()).filter {
            (it.date.isEqual(startDate) || it.date.isAfter(startDate)) &&
            (it.date.isEqual(endDate) || it.date.isBefore(endDate))
        }.sortedBy { it.date }
    }
}
