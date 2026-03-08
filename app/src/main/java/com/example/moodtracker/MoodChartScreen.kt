package com.example.moodtracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import kotlin.math.pow
import kotlin.math.sqrt

data class PlottedPoint(
    val xIndex: Int,
    val yValue: Float, // Normalized [-5, 5]
    val date: String,
    val metricName: String,
    val originalValue: String,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MoodChartScreen(entries: List<MoodEntry>, onBack: () -> Unit) {
    var selectedPoint by remember { mutableStateOf<PlottedPoint?>(null) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    
    val chartHeight = if (isLandscape) 300.dp else 400.dp

    val plottedPoints = remember(entries) {
        val list = mutableListOf<PlottedPoint>()
        entries.forEachIndexed { index, entry ->
            val dateStr = entry.date.format(DateTimeFormatter.ofPattern("MMM dd"))
            
            list.add(PlottedPoint(index, entry.happyLevel.toFloat(), dateStr, "Happy", entry.happyLevel.toString(), Color(0xFF4CAF50)))
            list.add(PlottedPoint(index, entry.cheerfulLevel.toFloat(), dateStr, "Cheerful", entry.cheerfulLevel.toString(), Color(0xFFFFC107)))
            
            val sleepScaled = (entry.sleepQuality.toFloat() / 10f) - 5f
            list.add(PlottedPoint(index, sleepScaled, dateStr, "Sleep", entry.sleepQuality.toString(), Color(0xFF2196F3)))
            
            val energyScaled = (entry.energyLevel.toFloat() / 10f) - 5f
            list.add(PlottedPoint(index, energyScaled, dateStr, "Energy", entry.energyLevel.toString(), Color(0xFFFF5722)))
            
            list.add(PlottedPoint(index, entry.socialBattery.toFloat(), dateStr, "Social", entry.socialBattery.toString(), Color(0xFF00BCD4)))
            list.add(PlottedPoint(index, entry.anxietyLevel.toFloat(), dateStr, "Anxiety", entry.anxietyLevel.toString(), Color(0xFF9C27B0)))
        }
        list
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Analytics", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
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
            
            // Tooltip / Selection Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedPoint != null) 
                        selectedPoint!!.color.copy(alpha = 0.15f) 
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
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
                                    .background(selectedPoint!!.color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    selectedPoint!!.originalValue,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    selectedPoint!!.metricName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = selectedPoint!!.color
                                )
                                Text(
                                    selectedPoint!!.date,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tap a data point to explore details", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Chart Title
            Text(
                "Metric Correlation",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
            )

            // Styled Scatter Plot Canvas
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
                                val lp = 60f
                                val rp = 20f
                                val tp = 40f
                                val bp = 60f
                                
                                val cw = size.width - lp - rp
                                val ch = size.height - tp - bp
                                val xStep = if (entries.size > 1) cw / (entries.size - 1) else cw
                                
                                var minDistance = Float.MAX_VALUE
                                var nearest: PlottedPoint? = null
                                
                                plottedPoints.forEach { point ->
                                    val px = lp + point.xIndex * xStep
                                    val py = tp + (1f - (point.yValue + 5f) / 10f) * ch
                                    
                                    val dist = sqrt((offset.x - px).pow(2) + (offset.y - py).pow(2))
                                    if (dist < 50f && dist < minDistance) {
                                        minDistance = dist
                                        nearest = point
                                    }
                                }
                                selectedPoint = nearest
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val lp = 60f
                        val rp = 20f
                        val tp = 40f
                        val bp = 60f
                        
                        val cw = size.width - lp - rp
                        val ch = size.height - tp - bp

                        // 1. Draw Grid Lines & Labels
                        for (i in -5..5) {
                            val yNorm = (i + 5f) / 10f
                            val yPos = tp + (1f - yNorm) * ch
                            
                            if (i == 0) {
                                drawLine(
                                    color = Color.LightGray.copy(alpha = 0.8f),
                                    start = Offset(lp, yPos),
                                    end = Offset(lp + cw, yPos),
                                    strokeWidth = 2f
                                )
                            } else {
                                drawLine(
                                    color = Color.LightGray.copy(alpha = 0.2f),
                                    start = Offset(lp, yPos),
                                    end = Offset(lp + cw, yPos),
                                    strokeWidth = 1f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                )
                            }
                            
                            drawContext.canvas.nativeCanvas.drawText(
                                i.toString(),
                                lp - 20f,
                                yPos + 10f,
                                android.graphics.Paint().apply {
                                    color = android.graphics.Color.GRAY
                                    textSize = 24f
                                    textAlign = android.graphics.Paint.Align.RIGHT
                                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                                }
                            )
                        }

                        // 2. Draw Data Points
                        val xStep = if (entries.size > 1) cw / (entries.size - 1) else cw
                        plottedPoints.forEach { point ->
                            val px = lp + point.xIndex * xStep
                            val py = tp + (1f - (point.yValue + 5f) / 10f) * ch
                            
                            if (selectedPoint == point) {
                                // Draw Highlight
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(point.color.copy(alpha = 0.4f), Color.Transparent),
                                        center = Offset(px, py),
                                        radius = 30f
                                    ),
                                    radius = 30f,
                                    center = Offset(px, py)
                                )
                                drawCircle(
                                    color = point.color,
                                    radius = 12f,
                                    center = Offset(px, py)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 12f,
                                    center = Offset(px, py),
                                    style = Stroke(width = 4f)
                                )
                            } else {
                                drawCircle(
                                    color = point.color.copy(alpha = 0.7f),
                                    radius = 8f,
                                    center = Offset(px, py)
                                )
                            }
                        }
                        
                        // 3. Draw Date Ticks
                        entries.forEachIndexed { index, _ ->
                            val xPos = lp + index * xStep
                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.5f),
                                start = Offset(xPos, tp + ch),
                                end = Offset(xPos, tp + ch + 10f),
                                strokeWidth = 2f
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Legend Section
            SectionCard(title = "Legend") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LegendItem("Happy", Color(0xFF4CAF50))
                    LegendItem("Cheerful", Color(0xFFFFC107))
                    LegendItem("Sleep", Color(0xFF2196F3))
                    LegendItem("Energy", Color(0xFFFF5722))
                    LegendItem("Social", Color(0xFF00BCD4))
                    LegendItem("Anxiety", Color(0xFF9C27B0))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Text(
                    "Note: All metrics are normalized to a shared -5 to +5 scale for better visual correlation analysis. Tap dots to view original raw values.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            label, 
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}
