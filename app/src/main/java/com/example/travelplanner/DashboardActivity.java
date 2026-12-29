package com.example.travelplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        MaterialCardView cardTrips = findViewById(R.id.cardTrips);
        MaterialCardView cardAddTrip = findViewById(R.id.cardAddTrip);
        MaterialCardView cardChecklist = findViewById(R.id.cardChecklist);
        MaterialCardView cardReminders = findViewById(R.id.cardReminders);
        MaterialCardView cardProfile = findViewById(R.id.cardProfile);

        cardTrips.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, TripsActivity.class)));

        cardAddTrip.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, AddTripActivity.class)));

        cardChecklist.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, ChecklistActivity.class)));
        cardReminders.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, RemindersActivity.class)));
        cardProfile.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class)));
    }

    private void showSoon() {
        Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show();
    }
}