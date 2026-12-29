package com.example.travelplanner;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChecklistAdapter extends RecyclerView.Adapter<ChecklistAdapter.Holder> {

    public interface Listener {
        void onToggle(ChecklistItem item, boolean done);
        void onDelete(ChecklistItem item);
    }

    private final List<ChecklistItem> items;
    private final Listener listener;

    public ChecklistAdapter(List<ChecklistItem> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checklist, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ChecklistItem item = items.get(position);

        // Rows are reused, so remove the old listener before setting the state
        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setText(item.getText());
        holder.cbDone.setChecked(item.isDone());
        setStrike(holder.cbDone, item.isDone());

        holder.cbDone.setOnCheckedChangeListener((button, checked) -> {
            setStrike(holder.cbDone, checked);
            listener.onToggle(item, checked);
        });
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    // Crossed-out text for finished items
    private void setStrike(CheckBox box, boolean done) {
        if (done) {
            box.setPaintFlags(box.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            box.setPaintFlags(box.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        CheckBox cbDone;
        ImageButton btnDelete;

        Holder(@NonNull View itemView) {
            super(itemView);
            cbDone = itemView.findViewById(R.id.cbDone);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}