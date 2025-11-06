package com.example.examenprogramacionbryan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.examenprogramacionbryan.R;
import com.example.examenprogramacionbryan.worker.LogSyncWorker;

import java.util.concurrent.TimeUnit;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnGoToRegister = findViewById(R.id.btnGoToRegister);
        Button btnGoToUpload = findViewById(R.id.btnGoToUpload);
        Button btnGoToLogs = findViewById(R.id.btnGoToLogs);

        btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnGoToUpload.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UploadActivity.class);
            startActivity(intent);
        });

        btnGoToLogs.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LogViewerActivity.class);
            startActivity(intent);
        });

        scheduleLogSync();
    }

    private void scheduleLogSync() {
        PeriodicWorkRequest syncRequest = new PeriodicWorkRequest.Builder(
            LogSyncWorker.class,
            5, // Repetir cada 5 minutos
            TimeUnit.MINUTES)
            .build();

        WorkManager.getInstance(this).enqueue(syncRequest);
    }
}
