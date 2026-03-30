package com.example.moodtracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean -> }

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
                    
                    NavHost(navController = navController, startDestination = "main") {
                        composable("main") {
                            MainScreen(viewModel, onNavigateToData = { entries ->
                                navController.currentBackStackEntry?.savedStateHandle?.set("entries", entries)
                                navController.navigate("data")
                            })
                        }
                        composable("data") {
                            val entries = navController.previousBackStackEntry?.savedStateHandle?.get<List<MoodEntry>>("entries") ?: emptyList()
                            MoodChartScreen(entries = entries, onBack = { navController.popBackStack() })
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MoodViewModel, onNavigateToData: (List<MoodEntry>) -> Unit) {
    val context = LocalContext.current
    val happyLevel by viewModel.happyLevel.collectAsState()
    val cheerfulLevel by viewModel.cheerfulLevel.collectAsState()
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
    var analysisType by remember { mutableStateOf("Last N Days") }

    if (showCatchUpDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.skipCatchUp() },
            title = { Text("Missed a day?") },
            text = { Text("It looks like you didn't log your mood yesterday. Would you like to do that now?") },
            confirmButton = { Button(onClick = { viewModel.prepareCatchUp() }) { Text("Fill Yesterday") } },
            dismissButton = { TextButton(onClick = { viewModel.skipCatchUp() }) { Text("Skip") } }
        )
    }

    if (showAnalysisDialog) {
        AlertDialog(
            onDismissRequest = { showAnalysisDialog = false },
            title = { Text("Visualize Progress") },
            text = { 
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select analysis range:")
                    
                    val options = listOf("Last N Days", "Last Week", "Last Month", "Last Year", "Between Dates")
                    var expanded by remember { mutableStateOf(false) }
                    
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = analysisType,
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
                                    text = { Text(selectionOption) },
                                    onClick = {
                                        analysisType = selectionOption
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (analysisType == "Last N Days") {
                        OutlinedTextField(
                            value = nInput,
                            onValueChange = { nInput = it },
                            label = { Text("Number of days") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (analysisType == "Between Dates") {
                        run {
                            OutlinedTextField(
                                value = startDateInput,
                                onValueChange = { startDateInput = it },
                                label = { Text("Start Date (YYYY-MM-DD)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = endDateInput,
                                onValueChange = { endDateInput = it },
                                label = { Text("End Date (YYYY-MM-DD)") },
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
                        "Last N Days" -> {
                            val safeDays = (nInput.toIntOrNull() ?: 7).coerceAtLeast(1)
                            viewModel.getEntriesForLastDays(safeDays)
                        }
                        "Last Week" -> viewModel.getEntriesForLastDays(7)
                        "Last Month" -> viewModel.getEntriesForLastDays(30)
                        "Last Year" -> viewModel.getEntriesForLastDays(365)
                        "Between Dates" -> {
                            try {
                                val start = LocalDate.parse(startDateInput)
                                val end = LocalDate.parse(endDateInput)
                                viewModel.getEntriesInDateRange(start, end)
                            } catch (e: Exception) {
                                emptyList()
                            }
                        }
                        else -> emptyList()
                    }
                    onNavigateToData(entries)
                }) { Text("Analyze") }
            },
            dismissButton = { TextButton(onClick = { showAnalysisDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Mood Tracker", 
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall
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
                            text = currentDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "How are you feeling today?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            SectionCard(title = "Core Mood") {
                MoodNumberInput(
                    label = "Happy", 
                    value = happyLevel, 
                    onValueChange = viewModel::onHappyLevelChange, 
                    range = -5..5,
                    startIcon = Icons.Rounded.SentimentVeryDissatisfied, 
                    endIcon = Icons.Rounded.SentimentVerySatisfied,
                    color = Color(0xFF4CAF50)
                )
                MoodNumberInput(
                    label = "Cheerful", 
                    value = cheerfulLevel, 
                    onValueChange = viewModel::onCheerfulLevelChange, 
                    range = -5..5,
                    startIcon = Icons.Rounded.MoodBad, 
                    endIcon = Icons.Rounded.Mood,
                    color = Color(0xFFFFC107)
                )
            }

            SectionCard(title = "Vitality") {
                MoodNumberInput(label = "Sleep Quality", value = sleepQuality, onValueChange = viewModel::onSleepQualityChange, range = 0..100, color = Color(0xFF2196F3))
                MoodNumberInput(label = "Energy Level", value = energyLevel, onValueChange = viewModel::onEnergyLevelChange, range = 0..100, color = Color(0xFFFF5722))
                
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
                    Text("Exercise Today?", modifier = Modifier.weight(1f))
                    Switch(checked = exercise, onCheckedChange = viewModel::onExerciseChange)
                }
            }

            SectionCard(title = "Social & Anxiety") {
                MoodNumberInput(label = "Anxiety", value = anxietyLevel, onValueChange = viewModel::onAnxietyLevelChange, range = 0..5, color = Color(0xFF9C27B0))
                MoodNumberInput(label = "Desired Social Battery", value = socialBattery, onValueChange = viewModel::onSocialBatteryChange, range = -5..5, color = Color(0xFF00BCD4))
            }

            SectionCard(title = "Weather") {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween, 
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    listOf("☀️ Sunny", "☁️ Cloudy", "🌧️ Rainy", "❄️ Snowy").forEach { option ->
                        FilterChip(
                            selected = weather == option,
                            onClick = { viewModel.onWeatherChange(option) },
                            label = { Text(option) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            SectionCard(title = "Remarks") {
                OutlinedTextField(
                    value = eventRemarks, 
                    onValueChange = viewModel::onEventRemarksChange, 
                    label = { Text("Special Events") }, 
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Rounded.Event, contentDescription = null) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = foodRemarks, 
                    onValueChange = viewModel::onFoodRemarksChange, 
                    label = { Text("Food & Drinks") }, 
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Rounded.Restaurant, contentDescription = null) }
                )
            }

            Button(
                onClick = { viewModel.saveEntry() }, 
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Daily Entry", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), 
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.shareBackup(context) }, 
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export")
                }
                FilledTonalButton(
                    onClick = { showAnalysisDialog = true }, 
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.BarChart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyze")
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
    color: Color = MaterialTheme.colorScheme.primary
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
            label = { Text("$label (${range.first} to ${range.last})") },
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
                text = "Please enter a valid number.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
