package com.example.travelplanner;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class ChecklistActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private RecyclerView rvChecklist;
    private TextView tvEmpty;
    private TextInputLayout tilItem;
    private TextInputEditText etItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checklist);

        // Keep the title bar below the clock and battery
        View title = findViewById(R.id.tvChecklistTitle);
        int basePaddingTop = title.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            title.setPadding(title.getPaddingLeft(), basePaddingTop + bars.top,
                    title.getPaddingRight(), title.getPaddingBottom());
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);
        rvChecklist = findViewById(R.id.rvChecklist);
        tvEmpty = findViewById(R.id.tvChecklistEmpty);
        tilItem = findViewById(R.id.tilItem);
        etItem = findViewById(R.id.etItem);
        rvChecklist.setLayoutManager(new LinearLayoutManager(this));

        Button btnAdd = findViewById(R.id.btnAddItem);
        btnAdd.setOnClickListener(v -> addItem());

        loadItems();
    }

    private void addItem() {
        String text = etItem.getText().toString().trim();
        tilItem.setError(null);

        if (text.isEmpty()) {
            tilItem.setError(getString(R.string.error_item_empty));
            return;
        }
        db.addChecklistItem(text);
        etItem.setText("");
        loadItems();
    }

    private void loadItems() {
        List<ChecklistItem> items = db.getChecklist();
        rvChecklist.setAdapter(new ChecklistAdapter(items, new ChecklistAdapter.Listener() {
            @Override
            public void onToggle(ChecklistItem item, boolean done) {
                db.setChecklistDone(item.getId(), done);
                // Not reloading here: the checkbox is already updated on screen
            }

            @Override
            public void onDelete(ChecklistItem item) {
                db.deleteChecklistItem(item.getId());
                loadItems();
            }
        }));
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }
}