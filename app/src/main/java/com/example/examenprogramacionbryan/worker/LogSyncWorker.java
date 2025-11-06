package com.example.examenprogramacionbryan.worker;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.examenprogramacionbryan.database.AppDatabase;
import com.example.examenprogramacionbryan.database.LogApp;
import com.example.examenprogramacionbryan.database.LogDao;
import com.example.examenprogramacionbryan.network.ApiClient;

import java.io.IOException;
import java.util.List;

import retrofit2.Response;

public class LogSyncWorker extends Worker {

    private static final String WEBHOOK_URL = "https://webhook.site/b197bf6a-861e-4310-87a1-7c4135cb928d";

    public LogSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d("LogSyncWorker", "Iniciando tarea de sincronización de logs.");

        try {
            AppDatabase db = AppDatabaseSingleton.getInstance(getApplicationContext());
            LogDao logDao = db.logDao();
            List<LogApp> logs = logDao.getAllLogs();

            if (logs.isEmpty()) {
                Log.d("LogSyncWorker", "No hay logs para sincronizar.");
                return Result.success();
            }

            Log.d("LogSyncWorker", "Enviando " + logs.size() + " logs al servidor.");
            Response<Void> response = ApiClient.getClient().syncLogs(WEBHOOK_URL, logs).execute();

            if (response.isSuccessful()) {
                logDao.deleteAllLogs();
                Log.d("LogSyncWorker", "Logs sincronizados y eliminados localmente.");
                return Result.success();
            } else {
                Log.e("LogSyncWorker", "Fallo en la sincronización del servidor. Código: " + response.code());
                return Result.retry();
            }

        } catch (IOException e) {
            Log.e("LogSyncWorker", "Error de red durante la sincronización de logs.", e);
            return Result.retry();
        } catch (Exception e) {
            Log.e("LogSyncWorker", "Error general durante la sincronización de logs.", e);
            return Result.failure();
        }
    }
}
