package com.example.climaya

// ---- Respuesta de la Geocoding API ----
data class GeoResponse(val results: List<GeoResult>?)

data class GeoResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val admin1: String?
)

// ---- Respuesta de la Forecast API ----
data class ForecastResponse(val current: Current, val daily: Daily)

data class Current(
    val temperature_2m: Double,
    val relative_humidity_2m: Int,
    val apparent_temperature: Double,
    val weather_code: Int,
    val wind_speed_10m: Double
)

data class Daily(
    val time: List<String>,
    val weather_code: List<Int>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    val precipitation_probability_max: List<Int?>
)
