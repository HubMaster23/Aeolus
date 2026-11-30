package com.example.climaya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction

// Paleta inspirada en el ícono: noche de tormenta, cielo, sol dorado y crema
private val Navy = Color(0xFF1B2A4A)
private val Storm = Color(0xFF3B5E8C)
private val Sky = Color(0xFF5B9BC4)
private val Gold = Color(0xFFF6B93B)
private val Cream = Color(0xFFFFF6E0)
private val Glass = Color(0x26FFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) { WeatherScreen() }
            }
        }
    }
}

@Composable
fun WeatherScreen(vm: WeatherViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var query by remember { mutableStateOf("") }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy, Storm, Sky)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text(
                "Aeolus",
                color = Gold,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineLarge
            )
            Text("El clima, según los dioses", color = Cream)
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Ciudad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { vm.search(query) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Cream.copy(alpha = 0.6f),
                        focusedLabelColor = Gold,
                        unfocusedLabelColor = Cream,
                        cursorColor = Gold
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { vm.search(query) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Navy
                    )
                ) { Text("Buscar", fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(16.dp))

            when (val s = state) {
                UiState.Idle -> Text("Escribe una ciudad para ver su clima.", color = Cream)
                UiState.Loading -> CircularProgressIndicator(color = Gold)
                is UiState.Error -> Text(s.message, color = Color(0xFFFFB4AB))
                is UiState.Success -> {
                    val c = s.data.current
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Glass,
                            contentColor = Color.White
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(s.city, style = MaterialTheme.typography.titleMedium, color = Cream)
                            Text("${c.temperature_2m}°C", fontSize = 48.sp, fontWeight = FontWeight.Bold)
                            Text(weatherDescription(c.weather_code))
                            Text("Sensación: ${c.apparent_temperature}°C")
                            Text("Humedad: ${c.relative_humidity_2m}%")
                            Text("Viento: ${c.wind_speed_10m} km/h")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Gold.copy(alpha = 0.22f),
                            contentColor = Gold
                        )
                    ) {
                        Text(
                            "⚡ " + godPhrase(c.weather_code, c.wind_speed_10m),
                            modifier = Modifier.padding(16.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Próximos días",
                        style = MaterialTheme.typography.titleMedium,
                        color = Gold
                    )
                    Spacer(Modifier.height(8.dp))
                    val d = s.data.daily
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Glass,
                            contentColor = Color.White
                        )
                    ) {
                        LazyColumn(Modifier.padding(horizontal = 12.dp)) {
                            itemsIndexed(d.time) { i, date ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1.2f)) {
                                        Text(dayName(date), fontWeight = FontWeight.Bold)
                                        Text(
                                            if (i == 0) "Hoy" else shortDate(date),
                                            fontSize = 12.sp,
                                            color = Cream.copy(alpha = 0.8f)
                                        )
                                    }
                                    Text(
                                        weatherDescription(d.weather_code[i]),
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1.6f)
                                    )
                                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                        Text("${d.temperature_2m_min[i]}° / ${d.temperature_2m_max[i]}°")
                                        Text(
                                            "💧${d.precipitation_probability_max[i] ?: 0}%",
                                            fontSize = 12.sp,
                                            color = Sky
                                        )
                                    }
                                }
                                HorizontalDivider(color = Cream.copy(alpha = 0.2f))
                            }
                        }
                    }
                }
            }
        }
    }
}
