package uk.ac.chester.fieldjournal.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class JournalRepository(context: Context) {

    private val journalDao = JournalDatabase.getInstance(context).journalDao()
    private val locationProvider = LocationProvider(context)
    private val photoStore = PhotoStore(context)
    private val weatherService = WeatherService()

    val entries: Flow<List<JournalEntry>> = journalDao.getAll()

    suspend fun addEntry(photoPath: String, note: String, createdAt: Long) {
        val location = locationProvider.currentLocation()
        val weather = location?.let {
            weatherService.currentWeather(it.latitude, it.longitude)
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

    suspend fun deleteEntry(entry: JournalEntry) {
        journalDao.delete(entry)
        photoStore.delete(entry.photoPath)
    }
}
