package uk.ac.chester.fieldjournal.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class WeatherService {

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun currentWeather(latitude: Double, longitude: Double): CurrentWeather {
        val response: WeatherResponse = client.get(FORECAST_URL) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("current", "temperature_2m,weather_code")
        }.body()
        return response.current
    }

    private companion object {
        const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
    }
}
