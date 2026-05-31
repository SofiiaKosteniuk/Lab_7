package data.model;

import com.google.gson.annotations.SerializedName;

public class WeatherResponse {

    @SerializedName("location")
    public Location location;

    @SerializedName("current")
    public Current current;

    public static class Location {
        public String name;     // Назва міста
        public String country;  // Країна
        public double lat;      // Широта
        public double lon;      // Довгота
    }

    public static class Current {
        @SerializedName("temp_c")
        public double tempC;        // Температура в Цельсіях

        @SerializedName("pressure_mb")
        public double pressureMb;   // Тиск у мілібарах

        public int humidity;        // Вологість у %

        @SerializedName("precip_mm")
        public double precipMm;     // Опади в мм

        public Condition condition;
    }

    public static class Condition {
        public String text; // Опис погоди (наприклад, "Ясно", "Злива")
    }
}