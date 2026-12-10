package uk.ac.chester.fieldjournal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import uk.ac.chester.fieldjournal.data.JournalEntry
import uk.ac.chester.fieldjournal.ui.components.EntryMap
import uk.ac.chester.fieldjournal.ui.components.formatEntryDate
import uk.ac.chester.fieldjournal.ui.components.formatWeather
import uk.ac.chester.fieldjournal.ui.theme.FieldJournalTheme
import uk.ac.chester.fieldjournal.viewmodels.JournalViewModel
import java.io.File
import java.util.Locale

@Composable
fun EntryDetailScreen(
    entryId: Long,
    viewModel: JournalViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val entries by viewModel.entries.collectAsState()
    val entry = entries.find { it.id == entryId }

    if (entry != null) {
        EntryDetailContent(
            entry = entry,
            onBack = onBack,
            onDelete = {
                viewModel.deleteEntry(entry)
                onBack()
            },
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDetailContent(
    entry: JournalEntry,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this entry?") },
            text = { Text("The photo and note will be removed. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Entry") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete entry"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                model = File(entry.photoPath),
                contentDescription = "Photo for this entry",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Text(
                text = entry.note.ifBlank { "Untitled entry" },
                style = MaterialTheme.typography.titleLarge
            )
            DetailLine(
                label = "Date",
                value = formatEntryDate(entry.createdAt)
            )
            DetailLine(
                label = "Weather",
                value = formatWeather(entry.temperatureCelsius, entry.weatherCode)
                    ?: "Not recorded"
            )
            DetailLine(
                label = "Location",
                value = formatLocation(entry.latitude, entry.longitude)
                    ?: "Not recorded"
            )
            if (entry.latitude != null && entry.longitude != null) {
                EntryMap(
                    latitude = entry.latitude,
                    longitude = entry.longitude,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

fun formatLocation(latitude: Double?, longitude: Double?): String? {
    if (latitude == null || longitude == null) return null
    return String.format(Locale.UK, "%.4f, %.4f", latitude, longitude)
}

@Preview(showBackground = true)
@Composable
fun EntryDetailContentPreview() {
    FieldJournalTheme {
        EntryDetailContent(
            entry = JournalEntry(
                id = 1,
                photoPath = "",
                note = "Morning walk by the canal",
                createdAt = 1796900000000,
                latitude = 53.1934,
                longitude = -2.8931,
                temperatureCelsius = 10.2,
                weatherCode = 53
            ),
            onBack = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EntryDetailContentNoExtrasPreview() {
    FieldJournalTheme {
        EntryDetailContent(
            entry = JournalEntry(
                id = 2,
                photoPath = "",
                note = "",
                createdAt = 1796900000000
            ),
            onBack = {},
            onDelete = {}
        )
    }
}
