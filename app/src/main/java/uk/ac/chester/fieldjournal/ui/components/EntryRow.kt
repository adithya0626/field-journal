package uk.ac.chester.fieldjournal.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import uk.ac.chester.fieldjournal.data.JournalEntry
import uk.ac.chester.fieldjournal.data.weatherDescription
import uk.ac.chester.fieldjournal.ui.theme.FieldJournalTheme
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun EntryRow(
    entry: JournalEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = File(entry.photoPath),
            contentDescription = "Photo for this entry",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.note.ifBlank { "Untitled entry" },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatEntryDate(entry.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            formatWeather(entry.temperatureCelsius, entry.weatherCode)?.let { weather ->
                Text(
                    text = weather,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun formatEntryDate(millis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm")
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}

fun formatWeather(temperatureCelsius: Double?, weatherCode: Int?): String? {
    if (temperatureCelsius == null || weatherCode == null) return null
    return "${temperatureCelsius.roundToInt()}°C, ${weatherDescription(weatherCode)}"
}

@Preview(showBackground = true)
@Composable
fun EntryRowPreview() {
    FieldJournalTheme {
        EntryRow(
            entry = JournalEntry(
                id = 1,
                photoPath = "",
                note = "Morning walk by the canal",
                createdAt = 1796900000000,
                temperatureCelsius = 10.2,
                weatherCode = 53
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EntryRowNoNotePreview() {
    FieldJournalTheme {
        EntryRow(
            entry = JournalEntry(
                id = 2,
                photoPath = "",
                note = "",
                createdAt = 1796900000000
            ),
            onClick = {}
        )
    }
}
