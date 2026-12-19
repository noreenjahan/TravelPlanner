package com.example.travelplanner;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AddTripActivity extends AppCompatActivity {

    private TextInputLayout tilDestination, tilStart, tilEnd, tilBudget;
    private TextInputEditText etDestination, etStart, etEnd, etBudget;
    private int editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trip);

        // Push the banner below the status bar (clock, battery)
        View title = findViewById(R.id.tvFormTitle);
        int basePaddingTop = title.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            title.setPadding(title.getPaddingLeft(),
                    basePaddingTop + bars.top,
                    title.getPaddingRight(),
                    title.getPaddingBottom());
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        tilDestination = findViewById(R.id.tilDestination);
        tilStart = findViewById(R.id.tilStart);
        tilEnd = findViewById(R.id.tilEnd);
        tilBudget = findViewById(R.id.tilBudget);
        etDestination = findViewById(R.id.etDestination);
        etStart = findViewById(R.id.etStart);
        etEnd = findViewById(R.id.etEnd);
        etBudget = findViewById(R.id.etBudget);

        etStart.setOnClickListener(v -> showDatePicker(etStart, R.string.select_start_date));
        tilStart.setEndIconOnClickListener(v -> showDatePicker(etStart, R.string.select_start_date));
        etEnd.setOnClickListener(v -> showDatePicker(etEnd, R.string.select_end_date));
        tilEnd.setEndIconOnClickListener(v -> showDatePicker(etEnd, R.string.select_end_date));

        Button btnSave = findViewById(R.id.btnSaveTrip);
        btnSave.setOnClickListener(v -> saveTrip());

        // Edit mode: fill the form if a trip was passed in
        editId = getIntent().getIntExtra("trip_id", -1);
        if (editId != -1) {
            ((TextView) findViewById(R.id.tvFormTitle)).setText(R.string.edit_trip_title);
            etDestination.setText(getIntent().getStringExtra("destination"));
            etStart.setText(getIntent().getStringExtra("start"));
            etEnd.setText(getIntent().getStringExtra("end"));
            etBudget.setText(String.valueOf(getIntent().getIntExtra("budget", 0)));
        }

        // Ask for notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private void showDatePicker(TextInputEditText target, int titleRes) {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(titleRes)
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            target.setText(format.format(new Date(selection)));
        });

        picker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private void saveTrip() {
        String destination = etDestination.getText().toString().trim();
        String start = etStart.getText().toString().trim();
        String end = etEnd.getText().toString().trim();
        String budgetText = etBudget.getText().toString().trim();

        tilDestination.setError(null);
        tilStart.setError(null);
        tilEnd.setError(null);
        tilBudget.setError(null);

        if (destination.isEmpty()) {
            tilDestination.setError(getString(R.string.error_destination));
            return;
        }
        if (start.isEmpty()) {
            tilStart.setError(getString(R.string.error_start_date));
            return;
        }
        if (end.isEmpty()) {
            tilEnd.setError(getString(R.string.error_end_date));
            return;
        }
        if (end.compareTo(start) < 0) {
            tilEnd.setError(getString(R.string.error_end_before_start));
            return;
        }
        if (budgetText.isEmpty()) {
            tilBudget.setError(getString(R.string.error_budget));
            return;
        }

        int budget = Integer.parseInt(budgetText);
        DatabaseHelper helper = new DatabaseHelper(this);
        int tripId;
        if (editId == -1) {
            tripId = (int) helper.addTrip(destination, start, end, budget);
        } else {
            helper.updateTrip(editId, destination, start, end, budget);
            tripId = editId;
        }

        NotificationHelper.scheduleReminder(this, tripId, destination, start);
        NotificationHelper.show(this, tripId, getString(R.string.trip_saved), destination);

        Toast.makeText(this, R.string.trip_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}