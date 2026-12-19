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

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TripsActivity extends AppCompatActivity {

    private RecyclerView rvTrips;
    private TextView tvEmpty;
    private TabLayout tabLayout;
    private DatabaseHelper db;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trips);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawerLayout), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            findViewById(R.id.toolbar).setPadding(0, bars.top, 0, 0);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setupDrawer(toolbar);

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
    private void setupDrawer(Toolbar toolbar) {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        // Hamburger icon on the toolbar, white so it shows on purple
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.drawer_open, R.string.drawer_close);
        toggle.getDrawerArrowDrawable().setColor(
                ContextCompat.getColor(this, R.color.app_on_primary));
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Show the logged-in user in the drawer header
        String email = getSharedPreferences("users", MODE_PRIVATE).getString("currentEmail", "");
        View header = navigationView.getHeaderView(0);
        ((TextView) header.findViewById(R.id.tvNavName))
                .setText(new DatabaseHelper(this).getUserName(email));
        ((TextView) header.findViewById(R.id.tvNavEmail)).setText(email);

        navigationView.setCheckedItem(R.id.nav_trips);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            } else if (id == R.id.nav_add_trip) {
                startActivity(new Intent(this, AddTripActivity.class));
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_logout) {
                getSharedPreferences("users", MODE_PRIVATE)
                        .edit()
                        .putBoolean("isLoggedIn", false)
                        .remove("currentEmail")
                        .apply();
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
            // nav_trips: we are already here, just close the drawer

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Back button closes the drawer first
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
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

            @Override
            public void onGuide(Trip trip) {
                // "New York" becomes "New_York", the format Wikivoyage uses
                String url = "https://en.wikivoyage.org/wiki/"
                        + trip.getDestination().trim().replace(" ", "_");
                Intent intent = new Intent(TripsActivity.this, WebViewActivity.class);
                intent.putExtra("url", url);
                intent.putExtra("name", trip.getDestination());
                startActivity(intent);
            }
            @Override
            public void onWeather(Trip trip) {
                Intent intent = new Intent(TripsActivity.this, WeatherActivity.class);
                intent.putExtra("city", trip.getDestination().trim());
                startActivity(intent);
            }
            @Override
            public void onMap(Trip trip) {
                Intent intent = new Intent(TripsActivity.this, MapActivity.class);
                intent.putExtra("city", trip.getDestination().trim());
                startActivity(intent);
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
        } else if (id == R.id.action_backup) {
        String email = getSharedPreferences("users", MODE_PRIVATE).getString("currentEmail", "");
        CloudSync.backup(this, email,
                msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());
        return true;
    } else if (id == R.id.action_restore) {
            String email = getSharedPreferences("users", MODE_PRIVATE).getString("currentEmail", "");
            CloudSync.restore(this, email, msg -> {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                loadTrips();
            });
            return true;
        }
        else if (id == R.id.action_logout) {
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