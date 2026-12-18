package com.example.shalatku

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    prayers: List<Prayer>,
    prayerTimes: PrayerTimesUiState = PrayerTimesUiState.Success(prayers),
    onRefreshPrayerTimes: () -> Unit = {},
    onPrayerClick: (Prayer) -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null,
    reminder: String? = null,
    qiblaDirection: Double? = null,
    onLoad: () -> Unit = {},
    onLoadWithError: () -> Unit = {},
    onCancel: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    Column(modifier.padding(16.dp)) {
        Text("Shalatku", style = MaterialTheme.typography.headlineMedium)
        Text("Today's prayer times", style = MaterialTheme.typography.bodyMedium)
        
        Spacer(Modifier.height(16.dp))
        if (isLoading) {
            CircularProgressIndicator()
        }
        errorMessage?.let { msg ->
            Text("Error: $msg", color = MaterialTheme.colorScheme.error)
        }
        reminder?.let { r ->
            Text(r, style = MaterialTheme.typography.bodySmall)
        }
        qiblaDirection?.let { degrees ->
            Text("Qibla direction: ${degrees.roundToInt()}° from true North")
        }
        Row {
            Button(onClick = onLoad) { Text("Load") }
            Button(onClick = onLoadWithError) { Text("Load (fail)") }
            Button(onClick = onCancel) { Text("Cancel") }
        }
        PrayerTimesSection(state = prayerTimes, onRefresh = onRefreshPrayerTimes, onPrayerClick = onPrayerClick)
    }
}

@Composable
fun PrayerCard(prayer: Prayer, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(prayer.name, style = MaterialTheme.typography.titleMedium)
            Text(prayer.time, style = MaterialTheme.typography.titleMedium)
        }
    }
}