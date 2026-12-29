package com.example.travelplanner;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RemindersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminders);

        // Keep the title bar below the clock and battery
        View title = findViewById(R.id.tvRemindersTitle);
        int basePaddingTop = title.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            title.setPadding(title.getPaddingLeft(), basePaddingTop + bars.top,
                    title.getPaddingRight(), title.getPaddingBottom());
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        ListView lvReminders = findViewById(R.id.lvReminders);
        TextView tvEmpty = findViewById(R.id.tvRemindersEmpty);
        Button btnTest = findViewById(R.id.btnTestReminder);

        // Build one line of text per upcoming trip
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = format.format(new Date());
        List<String> lines = new ArrayList<>();

        for (Trip trip : new DatabaseHelper(this).getAllTrips()) {
            if (trip.getStartDate().compareTo(today) < 0) continue;   // already started
            try {
                Calendar cal = Calendar.getInstance();
                cal.setTime(format.parse(trip.getStartDate()));
                cal.add(Calendar.DAY_OF_MONTH, -1);                   // the day before
                lines.add(getString(R.string.reminder_line,
                        trip.getDestination(), format.format(cal.getTime())));
            } catch (ParseException e) {
                // skip a trip with a bad date
            }
        }

        // A default adapter: ArrayAdapter turns each String into a row
        lvReminders.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, lines));
        tvEmpty.setVisibility(lines.isEmpty() ? View.VISIBLE : View.GONE);

        btnTest.setOnClickListener(v -> NotificationHelper.show(this, 999,
                getString(R.string.test_reminder_title),
                getString(R.string.test_reminder_text)));
    }
}