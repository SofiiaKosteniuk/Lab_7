package data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class WeatherHistoryResponse {

    @SerializedName("forecast")
    public Forecast forecast;

    public static class Forecast {
        @SerializedName("forecastday")
        public List<ForecastDay> forecastDays;
    }

    public static class ForecastDay {
        public String date; // Дата дня (наприклад, "2026-05-10")
        public Day day;
    }

    public static class Day {
        @SerializedName("avgtemp_c")
        public double avgTempC;        // Середня температура за день

        @SerializedName("totalprecip_mm")
        public double totalPrecipMm;   // Кількість опадів в мм

        @SerializedName("avghumidity")
        public double avgHumidity;     // Середня вологість у %
    }
}