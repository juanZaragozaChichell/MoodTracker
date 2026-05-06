package com.example.moodtracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    entries: List<MoodEntry>,
    language: AppLanguage,
    text: AppText,
    onLanguageSelected: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val normalizedQuery = query.trim().lowercase(Locale.getDefault())
    val displayedEntries = remember(entries, normalizedQuery, language) {
        val sortedEntries = entries.sortedByDescending { it.date }
        if (normalizedQuery.isBlank()) {
            sortedEntries
        } else {
            sortedEntries.filter { entry ->
                searchableText(entry, text).contains(normalizedQuery)
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text.searchEntries, fontWeight = FontWeight.Bold) },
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text.search) },
                placeholder = { Text(text.searchPlaceholder) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = text.cancel)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )

            Text(
                text = if (query.isBlank()) text.recentEntries else text.searchEntries,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp)
            )

            if (entries.isEmpty()) {
                EmptySearchState(text.noEntriesYet)
            } else if (displayedEntries.isEmpty()) {
                EmptySearchState(text.noSearchResults)
            } else {
                displayedEntries.forEach { entry ->
                    SearchResultCard(
                        entry = entry,
                        language = language,
                        text = text
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EmptySearchState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun SearchResultCard(entry: MoodEntry, language: AppLanguage, text: AppText) {
    val dateFormatter = remember(language) {
        val locale = when (language) {
            AppLanguage.ES -> Locale.forLanguageTag("es-ES")
            AppLanguage.EN -> Locale.UK
            AppLanguage.VA -> Locale.forLanguageTag("ca-ES-valencia")
            AppLanguage.GL -> Locale.forLanguageTag("gl-ES")
            AppLanguage.EU -> Locale.forLanguageTag("eu-ES")
        }
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale)
    }
    val reflectionPreview = entry.reflection.ifBlank { text.reflectionPreviewEmpty }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.date.format(dateFormatter),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = weatherLabel(entry.weather, text),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = reflectionPreview,
                style = MaterialTheme.typography.bodyMedium,
                color = if (entry.reflection.isBlank()) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )

            if (entry.eventRemarks.isNotBlank()) {
                DetailLine(text.objectiveNotesPreview, entry.eventRemarks)
            }
            if (entry.foodRemarks.isNotBlank()) {
                DetailLine(text.foodPreview, entry.foodRemarks)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MoodDeltaPill(text.happyChange, entry.happyChange(), Color(0xFF2E7D32))
                MoodDeltaPill(text.cheerfulChange, entry.cheerfulChange(), Color(0xFFFF8F00))
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
        )
    }
}

@Composable
private fun MoodDeltaPill(label: String, value: Int, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = "$label: ${if (value > 0) "+$value" else value.toString()}",
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun searchableText(entry: MoodEntry, text: AppText): String {
    return listOf(
        entry.date.toString(),
        entry.reflection,
        entry.eventRemarks,
        entry.foodRemarks,
        entry.weather,
        weatherLabel(entry.weather, text),
        entry.sleepQuality.toString(),
        entry.energyLevel.toString(),
        entry.anxietyLevel.toString(),
        entry.socialBattery.toString(),
        entry.happyBeforeReflection.toString(),
        entry.cheerfulBeforeReflection.toString(),
        entry.happyAfterReflection.toString(),
        entry.cheerfulAfterReflection.toString()
    ).joinToString(" ").lowercase(Locale.getDefault())
}

private fun weatherLabel(storedValue: String, text: AppText): String {
    return when {
        storedValue.lowercase(Locale.US).contains("sunny") -> "☀️ ${text.sunny}"
        storedValue.lowercase(Locale.US).contains("cloudy") -> "☁️ ${text.cloudy}"
        storedValue.lowercase(Locale.US).contains("rainy") -> "🌧️ ${text.rainy}"
        storedValue.lowercase(Locale.US).contains("snowy") -> "❄️ ${text.snowy}"
        else -> storedValue
    }
}
