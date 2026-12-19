package com.example.travelplanner;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String destination = intent.getStringExtra("destination");
        int tripId = intent.getIntExtra("trip_id", 0);
        NotificationHelper.show(context, tripId,
                context.getString(R.string.reminder_title),
                context.getString(R.string.reminder_text, destination));
    }
}