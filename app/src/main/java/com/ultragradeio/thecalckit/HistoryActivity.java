package com.ultragradeio.thecalckit;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ultragradeio.thecalckit.adapter.HistoryAdapter;
import com.ultragradeio.thecalckit.database.AppDatabase;
import com.ultragradeio.thecalckit.database.HistoryEntity;

import java.util.Collections;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private TextView noHistoryTextView;
    private AppDatabase db;
    private Button clearHistoryButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        Toolbar toolbar = findViewById(R.id.toolbar_history);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        recyclerView = findViewById(R.id.rv_history);
        noHistoryTextView = findViewById(R.id.tv_no_history);
        clearHistoryButton = findViewById(R.id.btn_clear_history);
        db = AppDatabase.getDatabase(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadHistory();

        clearHistoryButton.setOnClickListener(v -> showClearHistoryConfirmationDialog());
    }

    private void loadHistory() {
        new Thread(() -> {
            List<HistoryEntity> historyList = db.historyDao().getAllHistory();
            runOnUiThread(() -> {
                if (historyList == null || historyList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    noHistoryTextView.setVisibility(View.VISIBLE);
                    clearHistoryButton.setVisibility(View.GONE);
                } else {
                    adapter = new HistoryAdapter(historyList);
                    recyclerView.setAdapter(adapter);
                    recyclerView.setVisibility(View.VISIBLE);
                    noHistoryTextView.setVisibility(View.GONE);
                    clearHistoryButton.setVisibility(View.VISIBLE);
                }
            });
        }).start();
    }

    private void showClearHistoryConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Are you sure you want to clear all history?")
                .setPositiveButton("Yes", (dialog, which) -> clearHistory())
                .setNegativeButton("No", null)
                .show();
    }

    private void clearHistory() {
        new Thread(() -> {
            db.historyDao().clearHistory();
            runOnUiThread(() -> loadHistory()); // Reload to show empty state
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed(); // Go back to the previous activity
        return true;
    }
}
