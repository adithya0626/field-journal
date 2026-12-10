package uk.ac.chester.fieldjournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import uk.ac.chester.fieldjournal.ui.screens.JournalListScreen
import uk.ac.chester.fieldjournal.ui.theme.FieldJournalTheme
import uk.ac.chester.fieldjournal.viewmodels.JournalViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: JournalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FieldJournalTheme {
                JournalListScreen(
                    viewModel = viewModel,
                    onNewEntry = {},
                    onEntrySelected = {}
                )
            }
        }
    }
}
