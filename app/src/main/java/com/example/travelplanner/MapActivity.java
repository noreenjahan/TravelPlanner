package com.example.travelplanner;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import org.osmdroid.config.IConfigurationProvider;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapActivity extends AppCompatActivity {

    private MapView mapView;
    private TextView tvMessage;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. osmdroid setup: must run BEFORE the map is inflated
        IConfigurationProvider config = Configuration.getInstance();
        config.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE));
        config.setUserAgentValue("TravelPlannerStudentApp/1.0 (reena10@gmail.com)");
        File base = new File(getCacheDir(), "osmdroid");
        config.setOsmdroidBasePath(base);
        config.setOsmdroidTileCache(new File(base, "tiles"));

        setContentView(R.layout.activity_map);

        // Keep the title bar below the clock and battery
        View title = findViewById(R.id.tvMapTitle);
        int basePaddingTop = title.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            title.setPadding(title.getPaddingLeft(), basePaddingTop + bars.top,
                    title.getPaddingRight(), title.getPaddingBottom());
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        mapView = findViewById(R.id.mapView);
        tvMessage = findViewById(R.id.tvMapMessage);

        // 2. Map style: standard OpenStreetMap, pinch to zoom
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(4.0);

        String city = getIntent().getStringExtra("city");
        if (city == null || city.isEmpty()) {
            showMessage(getString(R.string.map_not_found));
            return;
        }
        ((TextView) title).setText(city);
        findPlace(city);
    }

    private void findPlace(String city) {
        executor.execute(() -> {
            try {
                String url = "https://geocoding-api.open-meteo.com/v1/search?name="
                        + URLEncoder.encode(city, "UTF-8") + "&count=1";
                JSONObject geo = new JSONObject(httpGet(url));

                if (!geo.has("results")) {
                    runOnUiThread(() -> showMessage(getString(R.string.map_not_found)));
                    return;
                }
                JSONArray results = geo.getJSONArray("results");
                JSONObject place = results.getJSONObject(0);
                double lat = place.getDouble("latitude");
                double lon = place.getDouble("longitude");
                String name = place.getString("name");

                runOnUiThread(() -> showOnMap(lat, lon, name));
            } catch (Exception e) {
                runOnUiThread(() -> showMessage(getString(R.string.map_error)));
            }
        });
    }

    private void showOnMap(double lat, double lon, String name) {
        GeoPoint point = new GeoPoint(lat, lon);
        mapView.getController().setZoom(11.0);
        mapView.getController().setCenter(point);

        Marker marker = new Marker(mapView);
        marker.setPosition(point);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle(name);
        mapView.getOverlays().add(marker);
        marker.showInfoWindow();
        mapView.invalidate();
    }

    private void showMessage(String message) {
        tvMessage.setText(message);
        tvMessage.setVisibility(View.VISIBLE);
    }

    private String httpGet(String address) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(address).openConnection();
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

    // The map must pause and resume with the screen
    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}