package uk.ac.chester.fieldjournal.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import uk.ac.chester.fieldjournal.data.JournalEntry
import uk.ac.chester.fieldjournal.ui.components.EmptyJournal
import uk.ac.chester.fieldjournal.ui.components.EntryRow
import uk.ac.chester.fieldjournal.ui.theme.FieldJournalTheme
import uk.ac.chester.fieldjournal.viewmodels.JournalViewModel

@Composable
fun JournalListScreen(
    viewModel: JournalViewModel,
    onNewEntry: () -> Unit,
    onEntrySelected: (JournalEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries by viewModel.entries.collectAsState()

    JournalListContent(
        entries = entries,
        onNewEntry = onNewEntry,
        onEntrySelected = onEntrySelected,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalListContent(
    entries: List<JournalEntry>,
    onNewEntry: () -> Unit,
    onEntrySelected: (JournalEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text("Field Journal") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewEntry) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New entry"
                )
            }
        }
    ) { innerPadding ->
        if (entries.isEmpty()) {
            EmptyJournal(modifier = Modifier.padding(innerPadding))
        } else {
            LazyColumn(modifier = Modifier.padding(innerPadding)) {
                items(entries, key = { it.id }) { entry ->
                    EntryRow(
                        entry = entry,
                        onClick = { onEntrySelected(entry) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun JournalListContentPreview() {
    FieldJournalTheme {
        JournalListContent(
            entries = listOf(
                JournalEntry(
                    id = 1,
                    photoPath = "",
                    note = "Morning walk by the canal",
                    createdAt = 1796900000000
                ),
                JournalEntry(
                    id = 2,
                    photoPath = "",
                    note = "Old bridge at sunset",
                    createdAt = 1796800000000
                ),
                JournalEntry(
                    id = 3,
                    photoPath = "",
                    note = "",
                    createdAt = 1796700000000
                )
            ),
            onNewEntry = {},
            onEntrySelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun JournalListEmptyPreview() {
    FieldJournalTheme {
        JournalListContent(
            entries = emptyList(),
            onNewEntry = {},
            onEntrySelected = {}
        )
    }
}
