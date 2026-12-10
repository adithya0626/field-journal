package uk.ac.chester.fieldjournal.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.chester.fieldjournal.data.JournalDatabase
import uk.ac.chester.fieldjournal.data.JournalEntry

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val journalDao = JournalDatabase.getInstance(application).journalDao()

    val entries: StateFlow<List<JournalEntry>> = journalDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addEntry(photoPath: String, note: String) {
        viewModelScope.launch {
            journalDao.insert(
                JournalEntry(
                    photoPath = photoPath,
                    note = note,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }
}
