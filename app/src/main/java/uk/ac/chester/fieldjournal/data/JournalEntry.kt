package uk.ac.chester.fieldjournal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val photoPath: String,
    val note: String,
    val createdAt: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val temperatureCelsius: Double? = null,
    val weatherCode: Int? = null
)
