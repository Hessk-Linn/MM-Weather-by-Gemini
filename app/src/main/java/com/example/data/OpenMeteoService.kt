package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,precipitation,relative_humidity_2m,wind_speed_10m,weather_code"
    ): OpenMeteoResponse
}

data class OpenMeteoResponse(
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "current") val current: CurrentWeatherResponse?
)

data class CurrentWeatherResponse(
    @Json(name = "temperature_2m") val temperature2m: Double,
    @Json(name = "precipitation") val precipitation: Double,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Double,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double,
    @Json(name = "weather_code") val weatherCode: Int
)

object OpenMeteoClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: OpenMeteoApi = retrofit.create(OpenMeteoApi::class.java)

    /**
     * Map OpenMeteo weather codes to our local user-friendly system
     */
    fun mapWeatherCode(code: Int, precipitation: Double): String {
        return when (code) {
            0 -> "Fair"
            1, 2, 3 -> "Cloudy"
            45, 48 -> "Cloudy"
            51, 53, 55 -> "Heavy Rain"
            61, 63, 65 -> "Heavy Rain"
            80, 81, 82 -> "Torrential Rain"
            95 -> "Thunderstorm"
            96, 99 -> "Monsoon Storm"
            else -> {
                if (precipitation > 12.0) "Torrential Rain"
                else if (precipitation > 3.0) "Heavy Rain"
                else "Fair"
            }
        }
    }

    /**
     * Derive custom rain probabilities based on weather states and humidity
     */
    fun calculateRainProbability(code: Int, humidity: Int): Int {
        return when (code) {
            0 -> 10
            1, 2, 3 -> 35
            51, 53, 55 -> 75
            61, 63, 65 -> 85
            80, 81, 82 -> 95
            95, 96, 99 -> 100
            else -> humidity.coerceIn(0, 100)
        }
    }

    /**
     * Derive typical AQI estimate dynamically
     */
    fun calculateAqi(humidity: Int, precipitation: Double): Pair<Int, String> {
        val baseAqi = if (precipitation > 1.0) {
            (25..45).random() // rain washes air
        } else {
            (50..95).random()
        }
        val status = when {
            baseAqi <= 50 -> "Good"
            baseAqi <= 100 -> "Moderate"
            else -> "Unhealthy"
        }
        return Pair(baseAqi, status)
    }
}
