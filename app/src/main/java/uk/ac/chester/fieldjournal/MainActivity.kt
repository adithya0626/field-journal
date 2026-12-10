package uk.ac.chester.fieldjournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import uk.ac.chester.fieldjournal.ui.screens.FieldJournalApp
import uk.ac.chester.fieldjournal.ui.theme.FieldJournalTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FieldJournalTheme {
                FieldJournalApp()
            }
        }
    }
}
