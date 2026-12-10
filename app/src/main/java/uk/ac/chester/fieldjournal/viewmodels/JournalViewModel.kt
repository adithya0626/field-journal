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
import uk.ac.chester.fieldjournal.data.LocationProvider
import uk.ac.chester.fieldjournal.data.WeatherService

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val journalDao = JournalDatabase.getInstance(application).journalDao()
    private val locationProvider = LocationProvider(application)
    private val weatherService = WeatherService()

    val entries: StateFlow<List<JournalEntry>> = journalDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addEntry(photoPath: String, note: String) {
        val createdAt = System.currentTimeMillis()
        viewModelScope.launch {
            val location = locationProvider.currentLocation()
            val weather = location?.let {
                try {
                    weatherService.currentWeather(it.latitude, it.longitude)
                } catch (e: Exception) {
                    null
                }
            }
            journalDao.insert(
                JournalEntry(
                    photoPath = photoPath,
                    note = note,
                    createdAt = createdAt,
                    latitude = location?.latitude,
                    longitude = location?.longitude,
                    temperatureCelsius = weather?.temperatureCelsius,
                    weatherCode = weather?.weatherCode
                )
            )
        }
    }
}
