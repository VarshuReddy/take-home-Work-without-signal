package com.example.fieldvisits.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fieldvisits.data.Visit
import java.text.DateFormat
import java.util.Date

@Composable
fun TodayVisitsPage(
    onAddVisit: () -> Unit, viewModel: TodayVisitsViewModel = hiltViewModel()
) {
    val visits by viewModel.visits.collectAsState()
    Scaffold { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(20.dp)
        ) {
            Text("Today's visits", style = MaterialTheme.typography.headlineMedium)
            Text("Saved on this phone. Sync retries when connected.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAddVisit, modifier = Modifier.fillMaxWidth()) { Text("Log a visit") }
            Spacer(Modifier.height(12.dp))
            if (visits.isEmpty()) Text("No visits logged today yet.")
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visits, key = { it.id }) {
                    VisitCard(it, viewModel::retry) }
            }
        }
    }
}

@Composable
private fun VisitCard(visit: Visit, onRetry: (Long) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(visit.shopName, style = MaterialTheme.typography.titleMedium)
            Text(
                "${visit.outcome} · ${
                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(visit.createdAt))
                }"
            )
            if (visit.note.isNotBlank()) Text(visit.note)
            Text(if (visit.synced) "✓ Synced" else "● Pending")
            if (!visit.synced) {
                visit.syncError?.let { Text("Last attempt: $it") }
                TextButton(onClick = { onRetry(visit.id) }) { Text("Retry now") }
            }
        }
    }
}
