package data.api;

import com.google.gson.Gson;
import data.model.WeatherResponse;
import data.model.WeatherHistoryResponse;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class WeatherApiClient {
    // Сюди треба буде вставити твій безкоштовний ключ з сайту weatherapi.com
    private static final String API_KEY = "dc3d9e951e1d4a7dbe1145100261905";
    private static final String BASE_URL = "https://api.weatherapi.com/v1";

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    // Метод для отримання поточної погоди за координатами
    public static CompletableFuture<WeatherResponse> getCurrentWeather(double lat, double lon) {
        String url = String.format("%s/current.json?key=%s&q=%s,%s&lang=uk", BASE_URL, API_KEY, lat, lon);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenApply(json -> gson.fromJson(json, WeatherResponse.class));
    }

    // Метод для отримання погоди на конкретний день у минулому
    public static CompletableFuture<WeatherHistoryResponse> getWeatherForDate(double lat, double lon, String date) {
        String url = String.format("%s/history.json?key=%s&q=%s,%s&dt=%s&lang=uk", BASE_URL, API_KEY, lat, lon, date);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenApply(json -> gson.fromJson(json, WeatherHistoryResponse.class));
    }
}