import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ui.WeatherAppScreen

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Weather API Система - Варіант 9"
    ) {
        // Запускаємо наш створений графічний екран
        WeatherAppScreen()
    }
}