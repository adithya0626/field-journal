package uk.ac.chester.fieldjournal.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.chester.fieldjournal.data.JournalEntry
import uk.ac.chester.fieldjournal.data.JournalRepository

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JournalRepository(application)

    val entries: StateFlow<List<JournalEntry>> = repository.entries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addEntry(photoPath: String, note: String) {
        val createdAt = System.currentTimeMillis()
        viewModelScope.launch {
            repository.addEntry(photoPath, note, createdAt)
        }
    }

    fun deleteEntry(entry: JournalEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }
}
