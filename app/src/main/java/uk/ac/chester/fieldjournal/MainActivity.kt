package uk.ac.chester.fieldjournal

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import uk.ac.chester.fieldjournal.ui.screens.FieldJournalApp
import uk.ac.chester.fieldjournal.ui.theme.FieldJournalTheme

class MainActivity : FragmentActivity() {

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
