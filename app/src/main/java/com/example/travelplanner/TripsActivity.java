package com.example.travelplanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TripsActivity extends AppCompatActivity {

    private RecyclerView rvTrips;
    private TextView tvEmpty;
    private TabLayout tabLayout;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trips);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = new DatabaseHelper(this);
        rvTrips = findViewById(R.id.rvTrips);
        tvEmpty = findViewById(R.id.tvEmpty);
        tabLayout = findViewById(R.id.tabLayout);
        rvTrips.setLayoutManager(new LinearLayoutManager(this));

        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_upcoming));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_past));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                loadTrips();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(TripsActivity.this, AddTripActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrips();
    }

    private void loadTrips() {
        boolean showUpcoming = tabLayout.getSelectedTabPosition() == 0;
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        List<Trip> filtered = new ArrayList<>();
        for (Trip trip : db.getAllTrips()) {
            boolean isUpcoming = trip.getEndDate().compareTo(today) >= 0;
            if (isUpcoming == showUpcoming) {
                filtered.add(trip);
            }
        }

        rvTrips.setAdapter(new TripAdapter(filtered, new TripAdapter.OnTripActionListener() {
            @Override
            public void onEdit(Trip trip) {
                Intent intent = new Intent(TripsActivity.this, AddTripActivity.class);
                intent.putExtra("trip_id", trip.getId());
                intent.putExtra("destination", trip.getDestination());
                intent.putExtra("start", trip.getStartDate());
                intent.putExtra("end", trip.getEndDate());
                intent.putExtra("budget", trip.getBudget());
                startActivity(intent);
            }

            @Override
            public void onDelete(Trip trip) {
                new MaterialAlertDialogBuilder(TripsActivity.this)
                        .setTitle(R.string.delete_title)
                        .setMessage(R.string.delete_message)
                        .setNegativeButton(R.string.btn_cancel, null)
                        .setPositiveButton(R.string.menu_delete, (dialog, which) -> {
                            db.deleteTrip(trip.getId());
                            Toast.makeText(TripsActivity.this, R.string.trip_deleted,
                                    Toast.LENGTH_SHORT).show();
                            loadTrips();
                        })
                        .show();
            }
        }));

        tvEmpty.setText(showUpcoming ? R.string.no_upcoming : R.string.no_past);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.trips_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add_trip) {
            startActivity(new Intent(this, AddTripActivity.class));
            return true;
        } else if (id == R.id.action_refresh) {
            loadTrips();
            Toast.makeText(this, R.string.menu_refresh, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            getSharedPreferences("users", MODE_PRIVATE)
                    .edit()
                    .putBoolean("isLoggedIn", false)
                    .remove("currentEmail")
                    .apply();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}