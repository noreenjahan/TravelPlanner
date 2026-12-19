package com.example.travelplanner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    public interface OnTripActionListener {
        void onEdit(Trip trip);
        void onDelete(Trip trip);
        void onGuide(Trip trip);
        void onWeather(Trip trip);
        void onMap(Trip trip);   // NEW
    }

    private final List<Trip> trips;
    private final OnTripActionListener listener;

    public TripAdapter(List<Trip> trips, OnTripActionListener listener) {
        this.trips = trips;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = trips.get(position);
        holder.tvDestination.setText(trip.getDestination());
        holder.tvDates.setText(holder.itemView.getContext()
                .getString(R.string.trip_dates, trip.getStartDate(), trip.getEndDate()));
        holder.tvBudget.setText(holder.itemView.getContext()
                .getString(R.string.trip_budget, trip.getBudget()));

        // POPUP MENU (tap the three dots)
        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.getMenuInflater().inflate(R.menu.trip_item_menu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.action_weather) {
                    listener.onWeather(trip);
                    return true;
                } else if (id == R.id.action_map) {
                    listener.onMap(trip);
                    return true;
                } else if (id == R.id.action_guide) {
                    listener.onGuide(trip);
                    return true;
                } else if (id == R.id.action_edit) {
                    listener.onEdit(trip);
                    return true;
                } else if (id == R.id.action_delete) {
                    listener.onDelete(trip);
                    return true;
                }
                return false;
            });
            popup.show();
        });

        // CONTEXT MENU (long-press the row)
        holder.itemView.setOnCreateContextMenuListener((menu, v, info) -> {
            menu.add(0, R.id.action_weather, 0, R.string.menu_weather)
                    .setOnMenuItemClickListener(item -> {
                        listener.onWeather(trip);
                        return true;
                    });
            menu.add(0, R.id.action_map, 1, R.string.menu_map)
                    .setOnMenuItemClickListener(item -> {
                        listener.onMap(trip);
                        return true;
                    });
            menu.add(0, R.id.action_guide, 2, R.string.menu_guide)
                    .setOnMenuItemClickListener(item -> {
                        listener.onGuide(trip);
                        return true;
                    });
            menu.add(0, R.id.action_edit, 3, R.string.menu_edit)
                    .setOnMenuItemClickListener(item -> {
                        listener.onEdit(trip);
                        return true;
                    });
            menu.add(0, R.id.action_delete, 4, R.string.menu_delete)
                    .setOnMenuItemClickListener(item -> {
                        listener.onDelete(trip);
                        return true;
                    });
        });
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView tvDestination, tvDates, tvBudget;
        ImageButton btnMore;

        TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvBudget = itemView.findViewById(R.id.tvBudget);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}