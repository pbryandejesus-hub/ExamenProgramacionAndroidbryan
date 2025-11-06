package com.example.examenprogramacionbryan.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examenprogramacionbryan.R;
import com.example.examenprogramacionbryan.database.AppDatabase;
import com.example.examenprogramacionbryan.database.LogApp;
import com.example.examenprogramacionbryan.worker.AppDatabaseSingleton;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LogViewerActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private LogAdapter adapter;
    private LinearLayout emptyView;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_viewer);

        recyclerView = findViewById(R.id.rvLogs);
        emptyView = findViewById(R.id.emptyView);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        // Añadir una línea divisoria
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(recyclerView.getContext(),
                layoutManager.getOrientation());
        recyclerView.addItemDecoration(dividerItemDecoration);

        // Cargar los logs desde la base de datos en un hilo secundario
        loadLogs();
    }

    private void loadLogs() {
        executor.execute(() -> {
            AppDatabase db = AppDatabaseSingleton.getInstance(getApplicationContext());
            List<LogApp> logList = db.logDao().getAllLogs();

            // Actualizar la UI en el hilo principal
            runOnUiThread(() -> {
                if (logList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    emptyView.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyView.setVisibility(View.GONE);
                    adapter = new LogAdapter(logList);
                    recyclerView.setAdapter(adapter);
                }
            });
        });
    }
}
