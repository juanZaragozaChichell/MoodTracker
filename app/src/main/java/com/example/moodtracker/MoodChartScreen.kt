package com.example.moodtracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

data class PlottedPoint(
    val xIndex: Int,
    val yValue: Float,
    val date: String,
    val metricName: String,
    val originalValue: String,
    val color: Color
)

private data class CorrelationMetric(
    val key: String,
    val label: String,
    val color: Color,
    val minValue: Float,
    val maxValue: Float,
    val value: (MoodEntry) -> Float
)

private data class CorrelationComparison(
    val xKey: String,
    val yKey: String
)

private data class CorrelationPoint(
    val xValue: Float,
    val yValue: Float,
    val date: String
)

private val correlationMetrics = listOf(
    CorrelationMetric(
        key = "happy_before",
        label = "Happy Before",
        color = Color(0xFF4CAF50),
        minValue = -5f,
        maxValue = 5f,
        value = { it.happyBeforeReflection.toFloat() }
    ),
    CorrelationMetric(
        key = "cheerful_before",
        label = "Cheerful Before",
        color = Color(0xFFFFC107),
        minValue = -5f,
        maxValue = 5f,
        value = { it.cheerfulBeforeReflection.toFloat() }
    ),
    CorrelationMetric(
        key = "happy_after",
        label = "Happy After",
        color = Color(0xFF2E7D32),
        minValue = -5f,
        maxValue = 5f,
        value = { it.happyAfterReflection.toFloat() }
    ),
    CorrelationMetric(
        key = "cheerful_after",
        label = "Cheerful After",
        color = Color(0xFFFF8F00),
        minValue = -5f,
        maxValue = 5f,
        value = { it.cheerfulAfterReflection.toFloat() }
    ),
    CorrelationMetric(
        key = "happy_change",
        label = "Happy Change",
        color = Color(0xFF795548),
        minValue = -10f,
        maxValue = 10f,
        value = { it.happyChange().toFloat() }
    ),
    CorrelationMetric(
        key = "cheerful_change",
        label = "Cheerful Change",
        color = Color(0xFF607D8B),
        minValue = -10f,
        maxValue = 10f,
        value = { it.cheerfulChange().toFloat() }
    ),
    CorrelationMetric(
        key = "sleep",
        label = "Sleep Quality",
        color = Color(0xFF2196F3),
        minValue = 0f,
        maxValue = 100f,
        value = { it.sleepQuality.toFloat() }
    ),
    CorrelationMetric(
        key = "energy",
        label = "Energy Level",
        color = Color(0xFFFF5722),
        minValue = 0f,
        maxValue = 100f,
        value = { it.energyLevel.toFloat() }
    ),
    CorrelationMetric(
        key = "social",
        label = "Social Battery",
        color = Color(0xFF00BCD4),
        minValue = -5f,
        maxValue = 5f,
        value = { it.socialBattery.toFloat() }
    ),
    CorrelationMetric(
        key = "anxiety",
        label = "Anxiety",
        color = Color(0xFF9C27B0),
        minValue = 0f,
        maxValue = 5f,
        value = { it.anxietyLevel.toFloat() }
    ),
    CorrelationMetric(
        key = "weather_index",
        label = "Weather (Sunny=1..Snowy=4)",
        color = Color(0xFFFFB300),
        minValue = 1f,
        maxValue = 4f,
        value = { weatherIndex(it) }
    )
)

private fun weatherIndex(entry: MoodEntry): Float {
    val weather = entry.weather.lowercase(Locale.US)
    return when {
        weather.contains("sunny") -> 1f
        weather.contains("cloudy") -> 2f
        weather.contains("rainy") -> 3f
        weather.contains("snowy") -> 4f
        else -> 0f
    }
}

private fun metricByKey(key: String): CorrelationMetric {
    return correlationMetrics.first { it.key == key }
}

private fun correlationLabel(comparison: CorrelationComparison, text: AppText): String {
    val x = metricByKey(comparison.xKey)
    val y = metricByKey(comparison.yKey)
    return "${text.metricLabel(x.key)} vs ${text.metricLabel(y.key)}"
}

private fun computePearsonCorrelation(points: List<CorrelationPoint>): Float? {
    if (points.size < 2) return null

    val meanX = points.map { it.xValue.toDouble() }.average()
    val meanY = points.map { it.yValue.toDouble() }.average()

    var covariance = 0.0
    var varianceX = 0.0
    var varianceY = 0.0

    points.forEach { point ->
        val dx = point.xValue - meanX
        val dy = point.yValue - meanY
        covariance += dx * dy
        varianceX += dx * dx
        varianceY += dy * dy
    }

    if (varianceX <= 0.0 || varianceY <= 0.0) return null
    return (covariance / sqrt(varianceX * varianceY)).toFloat()
}

private fun formatValue(value: Float): String {
    val roundedInt = value.toInt().toFloat()
    return if (abs(value - roundedInt) < 0.001f) {
        roundedInt.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MoodChartScreen(
    entries: List<MoodEntry>,
    language: AppLanguage,
    text: AppText,
    onLanguageSelected: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    var selectedTrendPoint by remember { mutableStateOf<PlottedPoint?>(null) }
    var selectedCorrelationPoint by remember { mutableStateOf<CorrelationPoint?>(null) }
    var showCorrelationDialog by remember { mutableStateOf(false) }
    var showCorrelations by remember { mutableStateOf(false) }
    val comparisons = remember { mutableStateListOf<CorrelationComparison>() }
    var activeComparisonIndex by remember { mutableIntStateOf(0) }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val chartHeight = if (isLandscape) 300.dp else 400.dp

    val plottedPoints = remember(entries, language) {
        val list = mutableListOf<PlottedPoint>()
        entries.forEachIndexed { index, entry ->
            val dateStr = entry.date.format(DateTimeFormatter.ofPattern("MMM dd"))

            list.add(PlottedPoint(index, entry.happyBeforeReflection.toFloat(), dateStr, text.metricLabel("happy_before"), entry.happyBeforeReflection.toString(), Color(0xFF4CAF50)))
            list.add(PlottedPoint(index, entry.cheerfulBeforeReflection.toFloat(), dateStr, text.metricLabel("cheerful_before"), entry.cheerfulBeforeReflection.toString(), Color(0xFFFFC107)))
            list.add(PlottedPoint(index, entry.happyAfterReflection.toFloat(), dateStr, text.metricLabel("happy_after"), entry.happyAfterReflection.toString(), Color(0xFF2E7D32)))
            list.add(PlottedPoint(index, entry.cheerfulAfterReflection.toFloat(), dateStr, text.metricLabel("cheerful_after"), entry.cheerfulAfterReflection.toString(), Color(0xFFFF8F00)))
            list.add(PlottedPoint(index, entry.happyChange().toFloat() / 2f, dateStr, text.metricLabel("happy_change"), entry.happyChange().toString(), Color(0xFF795548)))
            list.add(PlottedPoint(index, entry.cheerfulChange().toFloat() / 2f, dateStr, text.metricLabel("cheerful_change"), entry.cheerfulChange().toString(), Color(0xFF607D8B)))

            val sleepScaled = (entry.sleepQuality.toFloat() / 10f) - 5f
            list.add(PlottedPoint(index, sleepScaled, dateStr, text.metricLabel("sleep"), entry.sleepQuality.toString(), Color(0xFF2196F3)))

            val energyScaled = (entry.energyLevel.toFloat() / 10f) - 5f
            list.add(PlottedPoint(index, energyScaled, dateStr, text.metricLabel("energy"), entry.energyLevel.toString(), Color(0xFFFF5722)))

            list.add(PlottedPoint(index, entry.socialBattery.toFloat(), dateStr, text.metricLabel("social"), entry.socialBattery.toString(), Color(0xFF00BCD4)))
            list.add(PlottedPoint(index, entry.anxietyLevel.toFloat(), dateStr, text.metricLabel("anxiety"), entry.anxietyLevel.toString(), Color(0xFF9C27B0)))
        }
        list
    }

    val activeComparison = comparisons.getOrNull(activeComparisonIndex)
    val activeXMetric = activeComparison?.let { metricByKey(it.xKey) }
    val activeYMetric = activeComparison?.let { metricByKey(it.yKey) }
    val correlationPoints = remember(entries, activeComparison) {
        if (activeComparison == null) {
            emptyList()
        } else {
            val xMetric = metricByKey(activeComparison.xKey)
            val yMetric = metricByKey(activeComparison.yKey)
            entries.map { entry ->
                CorrelationPoint(
                    xValue = xMetric.value(entry),
                    yValue = yMetric.value(entry),
                    date = entry.date.format(DateTimeFormatter.ofPattern("MMM dd"))
                )
            }
        }
    }
    val correlationCoefficient = remember(correlationPoints) {
        computePearsonCorrelation(correlationPoints)
    }

    if (showCorrelationDialog) {
        AddCorrelationDialog(
            text = text,
            onDismiss = { showCorrelationDialog = false },
            onConfirm = { xKey, yKey ->
                val comparison = CorrelationComparison(xKey = xKey, yKey = yKey)
                val existingIndex = comparisons.indexOfFirst { it == comparison }
                if (existingIndex == -1) {
                    comparisons.add(comparison)
                    activeComparisonIndex = comparisons.lastIndex
                } else {
                    activeComparisonIndex = existingIndex
                }
                selectedCorrelationPoint = null
                showCorrelations = true
                showCorrelationDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text.analytics, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = text.back)
                    }
                },
                actions = {
                    LanguageSelectorButton(
                        language = language,
                        text = text,
                        onLanguageSelected = onLanguageSelected
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            if (showCorrelations && activeComparison != null && activeXMetric != null && activeYMetric != null) {
                CorrelationInfoCard(
                    selectedPoint = selectedCorrelationPoint,
                    xMetric = activeXMetric,
                    yMetric = activeYMetric,
                    text = text,
                    correlationCoefficient = correlationCoefficient,
                    sampleSize = correlationPoints.size
                )
            } else {
                TrendSelectionCard(selectedPoint = selectedTrendPoint, text = text)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = { showCorrelationDialog = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(text.showCorrelations)
                }
                if (showCorrelations) {
                    OutlinedButton(
                        onClick = {
                            showCorrelations = false
                            selectedCorrelationPoint = null
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(text.showTrends)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (showCorrelations && activeComparison != null && activeXMetric != null && activeYMetric != null) {
                Text(
                    text.correlationComparisons,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    comparisons.forEachIndexed { index, comparison ->
                        FilterChip(
                            selected = index == activeComparisonIndex,
                            onClick = {
                                activeComparisonIndex = index
                                selectedCorrelationPoint = null
                            },
                            label = { Text(correlationLabel(comparison, text)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "${text.metricLabel(activeXMetric.key)} vs ${text.metricLabel(activeYMetric.key)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                )

                CorrelationChart(
                    points = correlationPoints,
                    xMetric = activeXMetric,
                    yMetric = activeYMetric,
                    text = text,
                    selectedPoint = selectedCorrelationPoint,
                    onPointSelected = { selectedCorrelationPoint = it },
                    chartHeight = chartHeight
                )

                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    val includesWeather = activeXMetric.key == "weather_index" || activeYMetric.key == "weather_index"
                    val corrText = correlationCoefficient?.let {
                        String.format(Locale.US, "%.3f", it)
                    } ?: text.undefined
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${text.samplePearson}: $corrText, n = ${correlationPoints.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (includesWeather) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = text.weatherEncoding,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            } else {
                Text(
                    text.metricTrends,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                )

                TrendChart(
                    entries = entries,
                    plottedPoints = plottedPoints,
                    selectedPoint = selectedTrendPoint,
                    onPointSelected = { selectedTrendPoint = it },
                    chartHeight = chartHeight
                )

                Spacer(modifier = Modifier.height(24.dp))

                SectionCard(title = text.legend) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LegendItem(text.metricLabel("happy_before"), Color(0xFF4CAF50))
                        LegendItem(text.metricLabel("cheerful_before"), Color(0xFFFFC107))
                        LegendItem(text.metricLabel("happy_after"), Color(0xFF2E7D32))
                        LegendItem(text.metricLabel("cheerful_after"), Color(0xFFFF8F00))
                        LegendItem(text.metricLabel("happy_change"), Color(0xFF795548))
                        LegendItem(text.metricLabel("cheerful_change"), Color(0xFF607D8B))
                        LegendItem(text.metricLabel("sleep"), Color(0xFF2196F3))
                        LegendItem(text.metricLabel("energy"), Color(0xFFFF5722))
                        LegendItem(text.metricLabel("social"), Color(0xFF00BCD4))
                        LegendItem(text.metricLabel("anxiety"), Color(0xFF9C27B0))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Text(
                        text.trendNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCorrelationDialog(
    text: AppText,
    onDismiss: () -> Unit,
    onConfirm: (xKey: String, yKey: String) -> Unit
) {
    var selectedXKey by remember { mutableStateOf(correlationMetrics.first().key) }
    var selectedYKey by remember { mutableStateOf(correlationMetrics.drop(1).firstOrNull()?.key ?: correlationMetrics.first().key) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.addCorrelation) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CorrelationMetricDropdown(
                    label = text.xVariable,
                    selectedKey = selectedXKey,
                    text = text,
                    onSelected = { selectedXKey = it }
                )
                CorrelationMetricDropdown(
                    label = text.yVariable,
                    selectedKey = selectedYKey,
                    text = text,
                    onSelected = { selectedYKey = it }
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (selectedXKey == selectedYKey) {
                    error = text.chooseDifferentVariables
                } else {
                    onConfirm(selectedXKey, selectedYKey)
                }
            }) {
                Text(text.add)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text.cancel)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CorrelationMetricDropdown(
    label: String,
    selectedKey: String,
    text: AppText,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = text.metricLabel(selectedKey)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            correlationMetrics.forEach { metric ->
                DropdownMenuItem(
                    text = { Text(text.metricLabel(metric.key)) },
                    onClick = {
                        onSelected(metric.key)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CorrelationInfoCard(
    selectedPoint: CorrelationPoint?,
    xMetric: CorrelationMetric,
    yMetric: CorrelationMetric,
    text: AppText,
    correlationCoefficient: Float?,
    sampleSize: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (selectedPoint != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selectedPoint.date,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${text.metricLabel(xMetric.key)}: ${formatValue(selectedPoint.xValue)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = xMetric.color
                    )
                    Text(
                        text = "${text.metricLabel(yMetric.key)}: ${formatValue(selectedPoint.yValue)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = yMetric.color
                    )
                }
            } else {
                val corrText = correlationCoefficient?.let { String.format(Locale.US, "%.3f", it) } ?: text.undefined
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${text.metricLabel(xMetric.key)} vs ${text.metricLabel(yMetric.key)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${text.samplePearson} = $corrText (n = $sampleSize)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendSelectionCard(selectedPoint: PlottedPoint?, text: AppText) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selectedPoint != null) {
                selectedPoint.color.copy(alpha = 0.15f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (selectedPoint != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(selectedPoint.color, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            selectedPoint.originalValue,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            selectedPoint.metricName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = selectedPoint.color
                        )
                        Text(
                            selectedPoint.date,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text.tapDataPoint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendChart(
    entries: List<MoodEntry>,
    plottedPoints: List<PlottedPoint>,
    selectedPoint: PlottedPoint?,
    onPointSelected: (PlottedPoint?) -> Unit,
    chartHeight: androidx.compose.ui.unit.Dp
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .pointerInput(plottedPoints) {
                    detectTapGestures { offset ->
                        val leftPadding = 60f
                        val rightPadding = 20f
                        val topPadding = 40f
                        val bottomPadding = 60f
                        val chartWidth = size.width - leftPadding - rightPadding
                        val chartHeightPx = size.height - topPadding - bottomPadding
                        val xStep = if (entries.size > 1) chartWidth / (entries.size - 1) else chartWidth

                        var minDistance = Float.MAX_VALUE
                        var nearest: PlottedPoint? = null

                        plottedPoints.forEach { point ->
                            val px = leftPadding + point.xIndex * xStep
                            val py = topPadding + (1f - (point.yValue + 5f) / 10f) * chartHeightPx
                            val distance = sqrt((offset.x - px).pow(2) + (offset.y - py).pow(2))
                            if (distance < 50f && distance < minDistance) {
                                minDistance = distance
                                nearest = point
                            }
                        }
                        onPointSelected(nearest)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftPadding = 60f
                val rightPadding = 20f
                val topPadding = 40f
                val bottomPadding = 60f
                val chartWidth = size.width - leftPadding - rightPadding
                val chartHeightPx = size.height - topPadding - bottomPadding

                for (i in -5..5) {
                    val yNorm = (i + 5f) / 10f
                    val yPos = topPadding + (1f - yNorm) * chartHeightPx
                    if (i == 0) {
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.8f),
                            start = Offset(leftPadding, yPos),
                            end = Offset(leftPadding + chartWidth, yPos),
                            strokeWidth = 2f
                        )
                    } else {
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.2f),
                            start = Offset(leftPadding, yPos),
                            end = Offset(leftPadding + chartWidth, yPos),
                            strokeWidth = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    drawContext.canvas.nativeCanvas.drawText(
                        i.toString(),
                        leftPadding - 20f,
                        yPos + 10f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 24f
                            textAlign = android.graphics.Paint.Align.RIGHT
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                    )
                }

                val xStep = if (entries.size > 1) chartWidth / (entries.size - 1) else chartWidth

                plottedPoints.groupBy { it.metricName }.forEach { (_, points) ->
                    val lineColor = points.first().color
                    for (i in 0 until points.size - 1) {
                        val p1 = points[i]
                        val p2 = points[i + 1]

                        val x1 = leftPadding + p1.xIndex * xStep
                        val y1 = topPadding + (1f - (p1.yValue + 5f) / 10f) * chartHeightPx
                        val x2 = leftPadding + p2.xIndex * xStep
                        val y2 = topPadding + (1f - (p2.yValue + 5f) / 10f) * chartHeightPx

                        drawLine(
                            color = lineColor.copy(alpha = 0.5f),
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = 4f
                        )
                    }
                }

                plottedPoints.forEach { point ->
                    val px = leftPadding + point.xIndex * xStep
                    val py = topPadding + (1f - (point.yValue + 5f) / 10f) * chartHeightPx

                    if (selectedPoint == point) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(point.color.copy(alpha = 0.4f), Color.Transparent),
                                center = Offset(px, py),
                                radius = 30f
                            ),
                            radius = 30f,
                            center = Offset(px, py)
                        )
                        drawCircle(color = point.color, radius = 12f, center = Offset(px, py))
                        drawCircle(
                            color = Color.White,
                            radius = 12f,
                            center = Offset(px, py),
                            style = Stroke(width = 4f)
                        )
                    } else {
                        drawCircle(
                            color = point.color,
                            radius = 6f,
                            center = Offset(px, py)
                        )
                    }
                }

                entries.forEachIndexed { index, _ ->
                    val xPos = leftPadding + index * xStep
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.5f),
                        start = Offset(xPos, topPadding + chartHeightPx),
                        end = Offset(xPos, topPadding + chartHeightPx + 10f),
                        strokeWidth = 2f
                    )
                }
            }
        }
    }
}

@Composable
private fun CorrelationChart(
    points: List<CorrelationPoint>,
    xMetric: CorrelationMetric,
    yMetric: CorrelationMetric,
    text: AppText,
    selectedPoint: CorrelationPoint?,
    onPointSelected: (CorrelationPoint?) -> Unit,
    chartHeight: androidx.compose.ui.unit.Dp
) {
    val pointColor = Color(
        red = (xMetric.color.red + yMetric.color.red) / 2f,
        green = (xMetric.color.green + yMetric.color.green) / 2f,
        blue = (xMetric.color.blue + yMetric.color.blue) / 2f
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .pointerInput(points, xMetric, yMetric) {
                    detectTapGestures { offset ->
                        val leftPadding = 72f
                        val rightPadding = 24f
                        val topPadding = 32f
                        val bottomPadding = 64f
                        val chartWidth = size.width - leftPadding - rightPadding
                        val chartHeightPx = size.height - topPadding - bottomPadding

                        val xRange = (xMetric.maxValue - xMetric.minValue).coerceAtLeast(1f)
                        val yRange = (yMetric.maxValue - yMetric.minValue).coerceAtLeast(1f)

                        fun toOffset(point: CorrelationPoint): Offset {
                            val xNorm = (point.xValue - xMetric.minValue) / xRange
                            val yNorm = (point.yValue - yMetric.minValue) / yRange
                            val x = leftPadding + xNorm * chartWidth
                            val y = topPadding + (1f - yNorm) * chartHeightPx
                            return Offset(x, y)
                        }

                        var nearest: CorrelationPoint? = null
                        var minDistance = Float.MAX_VALUE
                        points.forEach { point ->
                            val pointOffset = toOffset(point)
                            val distance = sqrt((offset.x - pointOffset.x).pow(2) + (offset.y - pointOffset.y).pow(2))
                            if (distance < 42f && distance < minDistance) {
                                minDistance = distance
                                nearest = point
                            }
                        }
                        onPointSelected(nearest)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftPadding = 72f
                val rightPadding = 24f
                val topPadding = 32f
                val bottomPadding = 64f
                val chartWidth = size.width - leftPadding - rightPadding
                val chartHeightPx = size.height - topPadding - bottomPadding

                val xRange = (xMetric.maxValue - xMetric.minValue).coerceAtLeast(1f)
                val yRange = (yMetric.maxValue - yMetric.minValue).coerceAtLeast(1f)

                fun toOffset(point: CorrelationPoint): Offset {
                    val xNorm = (point.xValue - xMetric.minValue) / xRange
                    val yNorm = (point.yValue - yMetric.minValue) / yRange
                    val x = leftPadding + xNorm * chartWidth
                    val y = topPadding + (1f - yNorm) * chartHeightPx
                    return Offset(x, y)
                }

                for (step in 0..5) {
                    val frac = step / 5f
                    val x = leftPadding + frac * chartWidth
                    val y = topPadding + frac * chartHeightPx

                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.25f),
                        start = Offset(x, topPadding),
                        end = Offset(x, topPadding + chartHeightPx),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.25f),
                        start = Offset(leftPadding, y),
                        end = Offset(leftPadding + chartWidth, y),
                        strokeWidth = 1f
                    )

                    val xValue = xMetric.minValue + frac * xRange
                    val yValue = yMetric.maxValue - frac * yRange

                    drawContext.canvas.nativeCanvas.drawText(
                        formatValue(xValue),
                        x,
                        topPadding + chartHeightPx + 30f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 24f
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                    )

                    drawContext.canvas.nativeCanvas.drawText(
                        formatValue(yValue),
                        leftPadding - 12f,
                        y + 8f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 24f
                            textAlign = android.graphics.Paint.Align.RIGHT
                        }
                    )
                }

                drawLine(
                    color = Color.Gray.copy(alpha = 0.65f),
                    start = Offset(leftPadding, topPadding),
                    end = Offset(leftPadding, topPadding + chartHeightPx),
                    strokeWidth = 2.5f
                )
                drawLine(
                    color = Color.Gray.copy(alpha = 0.65f),
                    start = Offset(leftPadding, topPadding + chartHeightPx),
                    end = Offset(leftPadding + chartWidth, topPadding + chartHeightPx),
                    strokeWidth = 2.5f
                )

                drawContext.canvas.nativeCanvas.drawText(
                    text.metricLabel(xMetric.key),
                    leftPadding + chartWidth / 2f,
                    size.height - 6f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.DKGRAY
                        textSize = 28f
                        textAlign = android.graphics.Paint.Align.CENTER
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                )
                drawContext.canvas.nativeCanvas.drawText(
                    text.metricLabel(yMetric.key),
                    leftPadding,
                    topPadding - 10f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.DKGRAY
                        textSize = 28f
                        textAlign = android.graphics.Paint.Align.LEFT
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                )

                points.forEach { point ->
                    val pointOffset = toOffset(point)
                    if (selectedPoint == point) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(pointColor.copy(alpha = 0.35f), Color.Transparent),
                                center = pointOffset,
                                radius = 30f
                            ),
                            radius = 30f,
                            center = pointOffset
                        )
                        drawCircle(color = pointColor, radius = 11f, center = pointOffset)
                        drawCircle(
                            color = Color.White,
                            radius = 11f,
                            center = pointOffset,
                            style = Stroke(width = 3f)
                        )
                    } else {
                        drawCircle(
                            color = pointColor,
                            radius = 7f,
                            center = pointOffset
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}
