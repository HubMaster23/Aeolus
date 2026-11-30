package com.example.climaya

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data class Success(val city: String, val data: ForecastResponse) : UiState
    data class Error(val message: String) : UiState
}

class WeatherViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state

    fun search(city: String) {
        if (city.isBlank()) return
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val geo = RetrofitClient.api.searchCity(url = GEOCODING_URL, name = city.trim())
                val place = geo.results?.firstOrNull()
                if (place == null) {
                    _state.value = UiState.Error("No se encontró la ciudad")
                    return@launch
                }
                val forecast = RetrofitClient.api.getForecast(place.latitude, place.longitude)
                val label = listOfNotNull(place.name, place.admin1, place.country)
                    .joinToString(", ")
                _state.value = UiState.Success(label, forecast)
            } catch (e: Exception) {
                _state.value = UiState.Error("Error de conexión. Revisa tu internet.")
            }
        }
    }
}

// Traduce el código de clima WMO a texto
fun weatherDescription(code: Int): String = when (code) {
    0 -> "☀️ Despejado"
    1, 2 -> "🌤️ Parcialmente nublado"
    3 -> "☁️ Nublado"
    45, 48 -> "🌫️ Niebla"
    51, 53, 55 -> "🌦️ Llovizna"
    61, 63, 65 -> "🌧️ Lluvia"
    71, 73, 75 -> "❄️ Nieve"
    80, 81, 82 -> "🌧️ Chubascos"
    95, 96, 99 -> "⛈️ Tormenta"
    else -> "🌡️ Sin datos"
}

// Convierte "2026-11-30" en "Lunes", "Martes", etc.
fun dayName(date: String): String =
    LocalDate.parse(date).dayOfWeek
        .getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-MX"))
        .replaceFirstChar { it.uppercase() }

// Fecha corta "30/11" para mostrar debajo del nombre del día
fun shortDate(date: String): String {
    val d = LocalDate.parse(date)
    return "%02d/%02d".format(d.dayOfMonth, d.monthValue)
}

// Frase temática de los dioses griegos del clima según el código WMO
fun godPhrase(code: Int, wind: Double): String {
    val base = when (code) {
        0 -> "Helios reina hoy: el cielo está despejado."
        1, 2 -> "Eolo juega con las nubes, pero Helios sigue asomando."
        3 -> "Las nubes de Eolo cubren el cielo."
        45, 48 -> "Eolo envolvió la ciudad en niebla."
        51, 53, 55 -> "Una llovizna suave: Eolo susurra sobre la ciudad."
        61, 63, 65 -> "Zeus abre las nubes y la lluvia cae."
        71, 73, 75 -> "Eolo trae el frío y la nieve."
        80, 81, 82 -> "Eolo dirige los vientos y los chubascos."
        95, 96, 99 -> "¡Zeus lanza sus rayos! Hay tormenta."
        else -> "Los dioses guardan silencio hoy."
    }
    return if (wind >= 30) "$base Eolo sopla con fuerza." else base
}
