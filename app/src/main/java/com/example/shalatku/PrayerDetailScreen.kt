package com.example.shalatku

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PrayerDetailScreen(
    prayer: Prayer?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        if (prayer == null) {
            Text("Prayer not found")
        } else {
            Text(prayer.name, style = MaterialTheme.typography.headlineMedium)
            Text(prayer.time)
        }
        Button(onClick = onBack) { Text("Back") }
    }
}
