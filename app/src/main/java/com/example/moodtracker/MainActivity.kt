package com.example.moodtracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { _: Boolean -> }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            MoodTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val viewModel: MoodViewModel = viewModel()
                    var selectedLanguage by rememberSaveable { mutableStateOf(AppLanguage.fromSystem()) }
                    val text = appText(selectedLanguage)
                    
                    NavHost(navController = navController, startDestination = "main") {
                        composable("main") {
                            MainScreen(
                                viewModel = viewModel,
                                language = selectedLanguage,
                                text = text,
                                onLanguageSelected = { selectedLanguage = it },
                                onNavigateToSearch = { navController.navigate("search") },
                                onNavigateToData = { entries ->
                                    navController.currentBackStackEntry?.savedStateHandle?.set("entries", entries)
                                    navController.navigate("data")
                                }
                            )
                        }
                        composable("data") {
                            val entries = navController.previousBackStackEntry?.savedStateHandle?.get<List<MoodEntry>>("entries") ?: emptyList()
                            MoodChartScreen(
                                entries = entries,
                                language = selectedLanguage,
                                text = text,
                                onLanguageSelected = { selectedLanguage = it },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("search") {
                            SearchScreen(
                                entries = viewModel.getAllEntries(),
                                language = selectedLanguage,
                                text = text,
                                onLanguageSelected = { selectedLanguage = it },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoodTrackerTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme(
            primary = Color(0xFFD0BCFF),
            secondary = Color(0xFFCCC2DC),
            tertiary = Color(0xFFEFB8C8),
            background = Color(0xFF1C1B1F),
            surface = Color(0xFF1C1B1F)
        )
        else -> lightColorScheme(
            primary = Color(0xFF6750A4),
            secondary = Color(0xFF625B71),
            tertiary = Color(0xFF7D5260),
            background = Color(0xFFF6F6F6),
            surface = Color.White
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@Composable
fun LanguageSelectorButton(
    language: AppLanguage,
    text: AppText,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.semantics { contentDescription = text.switchLanguage }
        ) {
            Image(
                painter = painterResource(language.flagResId),
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppLanguage.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(option.flagResId),
                                contentDescription = null,
                                modifier = Modifier.size(28.dp)
                            )
                            Text("${option.shortCode} · ${option.displayName}")
                        }
                    },
                    onClick = {
                        onLanguageSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun appDateFormatter(language: AppLanguage): DateTimeFormatter {
    val locale = when (language) {
        AppLanguage.ES -> Locale.forLanguageTag("es-ES")
        AppLanguage.EN -> Locale.UK
        AppLanguage.VA -> Locale.forLanguageTag("ca-ES-valencia")
        AppLanguage.GL -> Locale.forLanguageTag("gl-ES")
        AppLanguage.EU -> Locale.forLanguageTag("eu-ES")
    }
    val pattern = if (language == AppLanguage.EN) "EEEE, MMMM d" else "EEEE, d MMMM"
    return DateTimeFormatter.ofPattern(pattern, locale)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MoodViewModel,
    language: AppLanguage,
    text: AppText,
    onLanguageSelected: (AppLanguage) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToData: (List<MoodEntry>) -> Unit
) {
    val context = LocalContext.current
    val entryStep by viewModel.entryStep.collectAsState()
    val happyBeforeReflection by viewModel.happyBeforeReflection.collectAsState()
    val cheerfulBeforeReflection by viewModel.cheerfulBeforeReflection.collectAsState()
    val reflection by viewModel.reflection.collectAsState()
    val happyAfterReflection by viewModel.happyAfterReflection.collectAsState()
    val cheerfulAfterReflection by viewModel.cheerfulAfterReflection.collectAsState()
    val sleepQuality by viewModel.sleepQuality.collectAsState()
    val energyLevel by viewModel.energyLevel.collectAsState()
    val exercise by viewModel.exercise.collectAsState()
    val anxietyLevel by viewModel.anxietyLevel.collectAsState()
    val weather by viewModel.weather.collectAsState()
    val socialBattery by viewModel.socialBattery.collectAsState()
    val eventRemarks by viewModel.eventRemarks.collectAsState()
    val foodRemarks by viewModel.foodRemarks.collectAsState()
    val showCatchUpDialog by viewModel.showCatchUpDialog.collectAsState()
    val currentDate by viewModel.currentDate.collectAsState()

    var showAnalysisDialog by remember { mutableStateOf(false) }
    var nInput by remember { mutableStateOf("7") }
    var startDateInput by remember { mutableStateOf(LocalDate.now().minusWeeks(1).toString()) }
    var endDateInput by remember { mutableStateOf(LocalDate.now().toString()) }
    var analysisType by remember { mutableStateOf(AnalysisRange.LAST_N_DAYS) }
    val stepTitles = listOf(
        text.objectiveInputs,
        text.beforeReflection,
        text.dailyReflection,
        text.afterReflection
    )
    val weatherOptions = listOf(
        "☀️ Sunny" to "☀️ ${text.sunny}",
        "☁️ Cloudy" to "☁️ ${text.cloudy}",
        "🌧️ Rainy" to "🌧️ ${text.rainy}",
        "❄️ Snowy" to "❄️ ${text.snowy}"
    )

    if (showCatchUpDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.skipCatchUp() },
            title = { Text(text.missedDayTitle) },
            text = { Text(text.missedDayBody) },
            confirmButton = { Button(onClick = { viewModel.prepareCatchUp() }) { Text(text.fillYesterday) } },
            dismissButton = { TextButton(onClick = { viewModel.skipCatchUp() }) { Text(text.skip) } }
        )
    }

    if (showAnalysisDialog) {
        AlertDialog(
            onDismissRequest = { showAnalysisDialog = false },
            title = { Text(text.visualizeProgress) },
            text = { 
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text.selectAnalysisRange)
                    
                    val options = listOf(
                        AnalysisRange.LAST_N_DAYS,
                        AnalysisRange.LAST_WEEK,
                        AnalysisRange.LAST_MONTH,
                        AnalysisRange.LAST_YEAR,
                        AnalysisRange.BETWEEN_DATES
                    )
                    var expanded by remember { mutableStateOf(false) }
                    
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = text.analysisRangeLabel(analysisType),
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            options.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(text.analysisRangeLabel(selectionOption)) },
                                    onClick = {
                                        analysisType = selectionOption
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (analysisType == AnalysisRange.LAST_N_DAYS) {
                        OutlinedTextField(
                            value = nInput,
                            onValueChange = { nInput = it },
                            label = { Text(text.numberOfDays) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (analysisType == AnalysisRange.BETWEEN_DATES) {
                        run {
                            OutlinedTextField(
                                value = startDateInput,
                                onValueChange = { startDateInput = it },
                                label = { Text(text.startDate) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = endDateInput,
                                onValueChange = { endDateInput = it },
                                label = { Text(text.endDate) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showAnalysisDialog = false
                    val entries = when (analysisType) {
                        AnalysisRange.LAST_N_DAYS -> {
                            val safeDays = (nInput.toIntOrNull() ?: 7).coerceAtLeast(1)
                            viewModel.getEntriesForLastDays(safeDays)
                        }
                        AnalysisRange.LAST_WEEK -> viewModel.getEntriesForLastDays(7)
                        AnalysisRange.LAST_MONTH -> viewModel.getEntriesForLastDays(30)
                        AnalysisRange.LAST_YEAR -> viewModel.getEntriesForLastDays(365)
                        AnalysisRange.BETWEEN_DATES -> {
                            try {
                                val start = LocalDate.parse(startDateInput)
                                val end = LocalDate.parse(endDateInput)
                                viewModel.getEntriesInDateRange(start, end)
                            } catch (e: Exception) {
                                emptyList()
                            }
                        }
                    }
                    onNavigateToData(entries)
                }) { Text(text.analyze) }
            },
            dismissButton = { TextButton(onClick = { showAnalysisDialog = false }) { Text(text.cancel) } }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        text.appTitle, 
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall
                    ) 
                },
                actions = {
                    LanguageSelectorButton(
                        language = language,
                        text = text,
                        onLanguageSelected = onLanguageSelected
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = currentDate.format(appDateFormatter(language)),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${text.step} ${entryStep + 1} ${text.of} ${stepTitles.size}: ${stepTitles[entryStep]}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = (entryStep + 1) / stepTitles.size.toFloat(),
                modifier = Modifier.fillMaxWidth()
            )

            when (entryStep) {
                0 -> {
                    SectionCard(title = text.vitality) {
                        MoodNumberInput(label = text.sleepQuality, value = sleepQuality, onValueChange = viewModel::onSleepQualityChange, range = 0..100, color = Color(0xFF2196F3), rangeSeparator = text.to, invalidNumberText = text.invalidNumber)
                        MoodNumberInput(label = text.energyLevel, value = energyLevel, onValueChange = viewModel::onEnergyLevelChange, range = 0..100, color = Color(0xFFFF5722), rangeSeparator = text.to, invalidNumberText = text.invalidNumber)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            Icon(
                                if (exercise) Icons.Rounded.DirectionsRun else Icons.Rounded.SelfImprovement,
                                contentDescription = null,
                                tint = if (exercise) Color(0xFF4CAF50) else Color.Gray
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text.exerciseToday, modifier = Modifier.weight(1f))
                            Switch(checked = exercise, onCheckedChange = viewModel::onExerciseChange)
                        }
                    }

                    SectionCard(title = text.socialAndAnxiety) {
                        MoodNumberInput(label = text.anxiety, value = anxietyLevel, onValueChange = viewModel::onAnxietyLevelChange, range = 0..5, color = Color(0xFF9C27B0), rangeSeparator = text.to, invalidNumberText = text.invalidNumber)
                        MoodNumberInput(label = text.desiredSocialBattery, value = socialBattery, onValueChange = viewModel::onSocialBatteryChange, range = -5..5, color = Color(0xFF00BCD4), rangeSeparator = text.to, invalidNumberText = text.invalidNumber)
                    }

                    SectionCard(title = text.weather) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        ) {
                            weatherOptions.forEach { (value, label) ->
                                FilterChip(
                                    selected = weather == value,
                                    onClick = { viewModel.onWeatherChange(value) },
                                    label = { Text(label) },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    SectionCard(title = text.objectiveNotes) {
                        OutlinedTextField(
                            value = eventRemarks,
                            onValueChange = viewModel::onEventRemarksChange,
                            label = { Text(text.specialEvents) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Rounded.Event, contentDescription = null) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = foodRemarks,
                            onValueChange = viewModel::onFoodRemarksChange,
                            label = { Text(text.foodAndDrinks) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Rounded.Restaurant, contentDescription = null) }
                        )
                    }
                }
                1 -> {
                    SectionCard(title = text.happyAndCheerful) {
                        MoodNumberInput(
                            label = text.happy,
                            value = happyBeforeReflection,
                            onValueChange = viewModel::onHappyBeforeReflectionChange,
                            range = -5..5,
                            startIcon = Icons.Rounded.SentimentVeryDissatisfied,
                            endIcon = Icons.Rounded.SentimentVerySatisfied,
                            color = Color(0xFF4CAF50),
                            rangeSeparator = text.to,
                            invalidNumberText = text.invalidNumber
                        )
                        MoodNumberInput(
                            label = text.cheerful,
                            value = cheerfulBeforeReflection,
                            onValueChange = viewModel::onCheerfulBeforeReflectionChange,
                            range = -5..5,
                            startIcon = Icons.Rounded.MoodBad,
                            endIcon = Icons.Rounded.Mood,
                            color = Color(0xFFFFC107),
                            rangeSeparator = text.to,
                            invalidNumberText = text.invalidNumber
                        )
                    }
                }
                2 -> {
                    SectionCard(title = text.reflectOnTheDay) {
                        OutlinedTextField(
                            value = reflection,
                            onValueChange = viewModel::onReflectionChange,
                            label = { Text(text.reflection) },
                            modifier = Modifier.fillMaxWidth().height(160.dp),
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Rounded.EditNote, contentDescription = null) },
                            supportingText = { Text("${reflection.length}/280") }
                        )
                    }
                }
                3 -> {
                    SectionCard(title = text.happyAndCheerfulAgain) {
                        MoodNumberInput(
                            label = text.happyAfterReflection,
                            value = happyAfterReflection,
                            onValueChange = viewModel::onHappyAfterReflectionChange,
                            range = -5..5,
                            startIcon = Icons.Rounded.SentimentVeryDissatisfied,
                            endIcon = Icons.Rounded.SentimentVerySatisfied,
                            color = Color(0xFF2E7D32),
                            rangeSeparator = text.to,
                            invalidNumberText = text.invalidNumber
                        )
                        MoodNumberInput(
                            label = text.cheerfulAfterReflection,
                            value = cheerfulAfterReflection,
                            onValueChange = viewModel::onCheerfulAfterReflectionChange,
                            range = -5..5,
                            startIcon = Icons.Rounded.MoodBad,
                            endIcon = Icons.Rounded.Mood,
                            color = Color(0xFFFF8F00),
                            rangeSeparator = text.to,
                            invalidNumberText = text.invalidNumber
                        )
                    }

                    SectionCard(title = text.perceptionShift) {
                        Text(
                            text = "${text.happyChange}: ${happyAfterReflection - happyBeforeReflection}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = "${text.cheerfulChange}: ${cheerfulAfterReflection - cheerfulBeforeReflection}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFF8F00)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = viewModel::previousEntryStep,
                    enabled = entryStep > 0,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text.back)
                }
                if (entryStep < stepTitles.lastIndex) {
                    Button(
                        onClick = viewModel::nextEntryStep,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(text.next, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null)
                    }
                } else {
                    Button(
                        onClick = { viewModel.saveEntry() },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text.save, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), 
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text.search)
                }
                OutlinedButton(
                    onClick = { viewModel.shareBackup(context, text.export) }, 
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text.export)
                }
                FilledTonalButton(
                    onClick = { showAnalysisDialog = true }, 
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.BarChart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text.analyze)
                }
            }
        }
    }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun MoodNumberInput(
    label: String, 
    value: Int, 
    onValueChange: (Int) -> Unit, 
    range: IntRange,
    startIcon: ImageVector? = null, 
    endIcon: ImageVector? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    rangeSeparator: String = "to",
    invalidNumberText: String = "Please enter a valid number."
) {
    var inputText by remember(value) { mutableStateOf(value.toString()) }
    val allowNegative = range.first < 0
    val keyboardType = if (allowNegative) KeyboardType.Text else KeyboardType.Number

    fun normalizeInput(text: String): String {
        val builder = StringBuilder()
        text.forEachIndexed { index, char ->
            when {
                char.isDigit() -> builder.append(char)
                allowNegative && char == '-' && index == 0 && builder.isEmpty() -> builder.append(char)
            }
        }
        return builder.toString()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(
                text = value.toString(), 
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        OutlinedTextField(
            value = inputText,
            onValueChange = { raw ->
                val normalized = normalizeInput(raw.trim())
                inputText = normalized

                if (normalized.isBlank() || (allowNegative && normalized == "-")) return@OutlinedTextField

                val parsed = normalized.toIntOrNull() ?: return@OutlinedTextField
                val clamped = parsed.coerceIn(range.first, range.last)
                onValueChange(clamped)
                if (clamped.toString() != normalized) {
                    inputText = clamped.toString()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("$label (${range.first} $rangeSeparator ${range.last})") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = ImeAction.Done
            ),
            leadingIcon = startIcon?.let {
                { Icon(it, contentDescription = null, tint = color.copy(alpha = 0.8f)) }
            },
            trailingIcon = endIcon?.let {
                { Icon(it, contentDescription = null, tint = color) }
            }
        )
        if (inputText.isNotBlank() && inputText != "-" && inputText.toIntOrNull() == null) {
            Text(
                text = invalidNumberText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
