package com.example.moodtracker

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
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
import java.io.File
import java.time.LocalDate
import java.util.Calendar

class MoodViewModel(application: Application) : AndroidViewModel(application) {

    private val _happyLevel = MutableStateFlow(0)
    val happyLevel: StateFlow<Int> = _happyLevel.asStateFlow()

    private val _cheerfulLevel = MutableStateFlow(0)
    val cheerfulLevel: StateFlow<Int> = _cheerfulLevel.asStateFlow()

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
        scheduleDailyReminder()
    }

    private fun checkCatchUp() {
        val yesterday = LocalDate.now().minusDays(1)
        if (!MoodStorage.hasEntry(getApplication(), yesterday)) {
            _showCatchUpDialog.value = true
        }
    }

    fun onHappyLevelChange(level: Int) { _happyLevel.value = level }
    fun onCheerfulLevelChange(level: Int) { _cheerfulLevel.value = level }
    fun onSleepQualityChange(value: Int) { _sleepQuality.value = value }
    fun onEnergyLevelChange(value: Int) { _energyLevel.value = value }
    fun onExerciseChange(value: Boolean) { _exercise.value = value }
    fun onAnxietyLevelChange(value: Int) { _anxietyLevel.value = value }
    fun onWeatherChange(value: String) { _weather.value = value }
    fun onSocialBatteryChange(value: Int) { _socialBattery.value = value }
    fun onEventRemarksChange(remarks: String) { _eventRemarks.value = remarks }
    fun onFoodRemarksChange(remarks: String) { _foodRemarks.value = remarks }

    fun saveEntry() {
        viewModelScope.launch {
            val entry = MoodEntry(
                date = _currentDate.value,
                happyLevel = _happyLevel.value,
                cheerfulLevel = _cheerfulLevel.value,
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
        _happyLevel.value = 0
        _cheerfulLevel.value = 0
        _sleepQuality.value = 50
        _energyLevel.value = 50
        _exercise.value = false
        _anxietyLevel.value = 0
        _weather.value = "☀️ Sunny"
        _socialBattery.value = 0
        _eventRemarks.value = ""
        _foodRemarks.value = ""
    }

    fun shareBackup(context: Context) {
        val file = File(context.filesDir, "mood_tracker.csv")
        if (!file.exists()) return

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "com.example.moodtracker.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Backup"))
    }

    private fun scheduleDailyReminder() {
        val alarmManager = getApplication<Application>().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(getApplication(), MoodReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 22)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis < System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun getRecentEntries(n: Int): List<MoodEntry> {
        return MoodStorage.getRecentEntries(getApplication(), n)
    }
}
