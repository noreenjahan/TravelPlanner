package com.example.travelplanner;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeatherActivity extends AppCompatActivity {

    private View progress, cardWeather;
    private TextView tvMessage, tvCity, tvTemp, tvCondition, tvWind;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        // Keep the title bar below the clock and battery
        View title = findViewById(R.id.tvWeatherTitle);
        int basePaddingTop = title.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            title.setPadding(title.getPaddingLeft(), basePaddingTop + bars.top,
                    title.getPaddingRight(), title.getPaddingBottom());
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        progress = findViewById(R.id.progress);
        cardWeather = findViewById(R.id.cardWeather);
        tvMessage = findViewById(R.id.tvMessage);
        tvCity = findViewById(R.id.tvCity);
        tvTemp = findViewById(R.id.tvTemp);
        tvCondition = findViewById(R.id.tvCondition);
        tvWind = findViewById(R.id.tvWind);

        String city = getIntent().getStringExtra("city");
        if (city == null || city.isEmpty()) {
            showMessage(getString(R.string.weather_not_found));
            return;
        }

        loadWeather(city);
    }

    private void loadWeather(String city) {
        // Everything inside execute(...) runs on a BACKGROUND thread
        executor.execute(() -> {
            try {
                // REQUEST 1: city name -> coordinates
                String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name="
                        + URLEncoder.encode(city, "UTF-8") + "&count=1";
                JSONObject geo = new JSONObject(httpGet(geoUrl));

                if (!geo.has("results")) {
                    runOnUiThread(() -> showMessage(getString(R.string.weather_not_found)));
                    return;
                }
                JSONArray results = geo.getJSONArray("results");
                JSONObject place = results.getJSONObject(0);
                double lat = place.getDouble("latitude");
                double lon = place.getDouble("longitude");
                String placeName = place.getString("name");
                String country = place.optString("country", "");

                // REQUEST 2: coordinates -> current weather
                String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + lat
                        + "&longitude=" + lon
                        + "&current=temperature_2m,wind_speed_10m,weather_code";
                JSONObject current = new JSONObject(httpGet(weatherUrl))
                        .getJSONObject("current");

                double temp = current.getDouble("temperature_2m");
                double wind = current.getDouble("wind_speed_10m");
                int code = current.getInt("weather_code");

                String heading = country.isEmpty() ? placeName : placeName + ", " + country;

                // Back to the UI thread: only it may touch views
                runOnUiThread(() -> showWeather(heading, temp, wind, code));

            } catch (Exception e) {
                runOnUiThread(() -> showMessage(getString(R.string.weather_error)));
            }
        });
    }

    // Sends a GET request and returns the response body as text
    private String httpGet(String address) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(address).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        conn.disconnect();
        return sb.toString();
    }

    private void showWeather(String heading, double temp, double wind, int code) {
        progress.setVisibility(View.GONE);
        tvMessage.setVisibility(View.GONE);
        cardWeather.setVisibility(View.VISIBLE);

        tvCity.setText(heading);
        tvTemp.setText(getString(R.string.weather_temp, temp));
        tvCondition.setText(describe(code));
        tvWind.setText(getString(R.string.weather_wind, wind));
    }

    private void showMessage(String message) {
        progress.setVisibility(View.GONE);
        cardWeather.setVisibility(View.GONE);
        tvMessage.setText(message);
        tvMessage.setVisibility(View.VISIBLE);
    }

    // Open-Meteo sends a number; we turn it into words
    private String describe(int code) {
        if (code == 0) return "Clear sky";
        if (code <= 3) return "Partly cloudy";
        if (code == 45 || code == 48) return "Fog";
        if (code >= 51 && code <= 57) return "Drizzle";
        if (code >= 61 && code <= 67) return "Rain";
        if (code >= 71 && code <= 77) return "Snow";
        if (code >= 80 && code <= 82) return "Rain showers";
        if (code >= 95) return "Thunderstorm";
        return "Unknown";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}