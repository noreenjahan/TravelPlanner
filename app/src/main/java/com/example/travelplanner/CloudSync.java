package com.example.travelplanner;

import android.content.Context;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CloudSync {

    public interface Callback {
        void onDone(String message);
    }

    private static CollectionReference tripsOf(String email) {
        return FirebaseFirestore.getInstance()
                .collection("users").document(email)
                .collection("trips");
    }

    // Local -> cloud
    public static void backup(Context context, String email, Callback callback) {
        List<Trip> trips = new DatabaseHelper(context).getAllTrips();
        if (trips.isEmpty()) {
            callback.onDone(context.getString(R.string.sync_nothing));
            return;
        }

        WriteBatch batch = FirebaseFirestore.getInstance().batch();
        for (Trip t : trips) {
            Map<String, Object> data = new HashMap<>();
            data.put("destination", t.getDestination());
            data.put("start", t.getStartDate());
            data.put("end", t.getEndDate());
            data.put("budget", t.getBudget());
            batch.set(tripsOf(email).document(String.valueOf(t.getId())), data);
        }

        batch.commit()
                .addOnSuccessListener(v -> callback.onDone(context.getString(R.string.sync_backup_ok)))
                .addOnFailureListener(e -> callback.onDone(context.getString(R.string.sync_failed)));
    }

    // Cloud -> local
    public static void restore(Context context, String email, Callback callback) {
        tripsOf(email).get()
                .addOnSuccessListener(snapshot -> {
                    List<Trip> trips = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot) {
                        Long budget = doc.getLong("budget");
                        trips.add(new Trip(
                                Integer.parseInt(doc.getId()),
                                doc.getString("destination"),
                                doc.getString("start"),
                                doc.getString("end"),
                                budget == null ? 0 : budget.intValue()));
                    }
                    if (trips.isEmpty()) {
                        callback.onDone(context.getString(R.string.sync_nothing));
                        return;
                    }
                    new DatabaseHelper(context).replaceAllTrips(trips);
                    callback.onDone(context.getString(R.string.sync_restore_ok));
                })
                .addOnFailureListener(e -> callback.onDone(context.getString(R.string.sync_failed)));
    }
}