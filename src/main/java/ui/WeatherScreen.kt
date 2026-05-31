package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import data.api.WeatherApiClient
import data.model.WeatherResponse
import data.model.WeatherHistoryResponse
import java.time.LocalDate

@Composable
fun WeatherAppScreen() {
    // Змінні для збереження того, що користувач вводить у текстові поля
    var latInput by remember { mutableStateOf("") }
    var lonInput by remember { mutableStateOf("") }

    // Список для збереження історії пошуку міст
    val searchHistory = remember { mutableStateListOf<WeatherResponse>() }

    // Змінна для збереження вибраного з історії міста
    var selectedCity by remember { mutableStateOf<WeatherResponse?>(null) }

    // Список для збереження історії погоди за минулі дні
    var historyDays by remember { mutableStateOf<List<WeatherHistoryResponse.ForecastDay>>(emptyList()) }
    var isLoadingHistory by remember { mutableStateOf(false) }

    // Головний контейнер на все вікно (ділимо екран на ліву і праву частини)
    Row(modifier = Modifier.fillMaxSize()) {

        // --- ЛІВА ПАНЕЛЬ: Введення координат та історія ---
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(300.dp)
                .background(Color(0xFFF3F4F6))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Пошук за координатами", fontSize = 18.sp, color = Color.Black)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = latInput,
                onValueChange = { latInput = it },
                label = { Text("Широта (напр. 49.83)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = lonInput,
                onValueChange = { lonInput = it },
                label = { Text("Довгота (напр. 24.01)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val lat = latInput.toDoubleOrNull()
                    val lon = lonInput.toDoubleOrNull()
                    if (lat != null && lon != null) {
                        // Викликаємо твій Java-клієнт!
                        WeatherApiClient.getCurrentWeather(lat, lon).thenAccept { response ->
                            if (response != null && response.location != null) {
                                // Перевіряємо, чи немає вже такого міста в історії
                                if (searchHistory.none { it.location.name == response.location.name }) {
                                    searchHistory.add(response)
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Пошук погоди")
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Історія пошуку:", fontSize = 16.sp, modifier = Modifier.align(Alignment.Start))

            // Відображення списку історії пошуку
            LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
                items(searchHistory) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                selectedCity = item
                                isLoadingHistory = true
                                historyDays = emptyList()

                                val tempHistoryList = mutableListOf<WeatherHistoryResponse.ForecastDay>()
                                val today = LocalDate.now()
                                var completedRequests = 0

                                // Цикл для отримання погоди за останні 14 днів (згідно з варіантом 9)
                                for (i in 1..14) {
                                    val pastDate = today.minusDays(i.toLong()).toString()
                                    WeatherApiClient.getWeatherForDate(item.location.lat, item.location.lon, pastDate)
                                        .thenAccept { historyResponse ->
                                            if (historyResponse?.forecast?.forecastDays != null) {
                                                synchronized(tempHistoryList) {
                                                    tempHistoryList.addAll(historyResponse.forecast.forecastDays)
                                                }
                                            }
                                            completedRequests++
                                            // Коли всі 14 днів завантажились — оновлюємо екран
                                            if (completedRequests == 14) {
                                                historyDays = tempHistoryList.sortedByDescending { it.date }
                                                isLoadingHistory = false
                                            }
                                        }
                                }
                            },
                        elevation = 3.dp
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${item.location.name}, ${item.location.country}", fontSize = 15.sp)
                            Text("Зараз: ${item.current.tempC}°C, ${item.current.condition.text}", fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // --- ПРАВА ПАНЕЛЬ: Деталі та динаміка за 14 днів ---
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            if (selectedCity == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Оберіть місто з історії, щоб побачити динаміку за 14 днів", color = Color.Gray, fontSize = 16.sp)
                }
            } else {
                Text("Динаміка погоди для: ${selectedCity!!.location.name}", fontSize = 22.sp)
                Spacer(modifier = Modifier.height(16.dp))

                if (isLoadingHistory) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator() // Крутилка завантаження
                    }
                } else {
                    // Таблиця результатів за 14 днів
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth().background(Color.LightGray).padding(8.dp)) {
                                Text("Дата", modifier = Modifier.weight(1f))
                                Text("Сер. Темп.", modifier = Modifier.weight(1f))
                                Text("Вологість", modifier = Modifier.weight(1f))
                                Text("Опади (мм)", modifier = Modifier.weight(1f))
                            }
                        }
                        items(historyDays) { dayRow ->
                            Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                Text(dayRow.date, modifier = Modifier.weight(1f))
                                Text("${dayRow.day.avgTempC} °C", modifier = Modifier.weight(1f))
                                Text("${dayRow.day.avgHumidity} %", modifier = Modifier.weight(1f))
                                Text("${dayRow.day.totalPrecipMm} мм", modifier = Modifier.weight(1f))
                            }
                            Divider()
                        }
                    }
                }
            }
        }
    }
}