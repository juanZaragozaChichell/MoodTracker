package com.example.moodtracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
                            MainScreen(viewModel, onNavigateToData = { n ->
                                val entries = viewModel.getRecentEntries(n)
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
    val colorScheme = lightColorScheme(
        primary = Color(0xFF6750A4),
        secondary = Color(0xFF625B71),
        tertiary = Color(0xFF7D5260),
        background = Color(0xFFF6F6F6),
        surface = Color.White
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MoodViewModel, onNavigateToData: (Int) -> Unit) {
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

    var showNInputDialog by remember { mutableStateOf(false) }
    var nInput by remember { mutableStateOf("7") }

    if (showCatchUpDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.skipCatchUp() },
            title = { Text("Missed a day?") },
            text = { Text("It looks like you didn't log your mood yesterday. Would you like to do that now?") },
            confirmButton = { Button(onClick = { viewModel.prepareCatchUp() }) { Text("Fill Yesterday") } },
            dismissButton = { TextButton(onClick = { viewModel.skipCatchUp() }) { Text("Skip") } }
        )
    }

    if (showNInputDialog) {
        AlertDialog(
            onDismissRequest = { showNInputDialog = false },
            title = { Text("Visualize Progress") },
            text = { 
                Column {
                    Text("How many days would you like to look back?")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nInput, 
                        onValueChange = { nInput = it }, 
                        label = { Text("Number of days") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showNInputDialog = false
                    onNavigateToData(nInput.toIntOrNull() ?: 7)
                }) { Text("Analyze") }
            },
            dismissButton = { TextButton(onClick = { showNInputDialog = false }) { Text("Cancel") } }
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
                MoodSlider(
                    label = "Happy", 
                    value = happyLevel, 
                    onValueChange = viewModel::onHappyLevelChange, 
                    range = -5f..5f, 
                    steps = 9, 
                    startIcon = Icons.Rounded.SentimentVeryDissatisfied, 
                    endIcon = Icons.Rounded.SentimentVerySatisfied,
                    color = Color(0xFF4CAF50)
                )
                MoodSlider(
                    label = "Cheerful", 
                    value = cheerfulLevel, 
                    onValueChange = viewModel::onCheerfulLevelChange, 
                    range = -5f..5f, 
                    steps = 9, 
                    startIcon = Icons.Rounded.MoodBad, 
                    endIcon = Icons.Rounded.Mood,
                    color = Color(0xFFFFC107)
                )
            }

            SectionCard(title = "Vitality") {
                MoodSlider(label = "Sleep Quality", value = sleepQuality, onValueChange = viewModel::onSleepQualityChange, range = 0f..100f, steps = 99, color = Color(0xFF2196F3))
                MoodSlider(label = "Energy Level", value = energyLevel, onValueChange = viewModel::onEnergyLevelChange, range = 0f..100f, steps = 99, color = Color(0xFFFF5722))
                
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
                MoodSlider(label = "Anxiety", value = anxietyLevel, onValueChange = viewModel::onAnxietyLevelChange, range = 0f..5f, steps = 4, color = Color(0xFF9C27B0))
                MoodSlider(label = "Desired Social Battery", value = socialBattery, onValueChange = viewModel::onSocialBatteryChange, range = -5f..5f, steps = 9, color = Color(0xFF00BCD4))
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
                    onClick = { showNInputDialog = true }, 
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
fun MoodSlider(
    label: String, 
    value: Int, 
    onValueChange: (Int) -> Unit, 
    range: ClosedFloatingPointRange<Float>, 
    steps: Int, 
    startIcon: androidx.compose.ui.graphics.vector.ImageVector? = null, 
    endIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    color: Color = MaterialTheme.colorScheme.primary
) {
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (startIcon != null) {
                Icon(startIcon, contentDescription = null, tint = color.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Slider(
                value = value.toFloat(), 
                onValueChange = { onValueChange(it.toInt()) }, 
                valueRange = range, 
                steps = steps, 
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = color,
                    activeTrackColor = color,
                    inactiveTrackColor = color.copy(alpha = 0.2f)
                )
            )
            if (endIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(endIcon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
        }
    }
}
