package com.example.examenprogramacionbryan.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.example.examenprogramacionbryan.R;
import com.example.examenprogramacionbryan.database.AppDatabase;
import com.example.examenprogramacionbryan.database.LogApp;
import com.example.examenprogramacionbryan.network.ApiClient;
import com.example.examenprogramacionbryan.ui.BaseActivity; // Importación añadida
import com.example.examenprogramacionbryan.worker.AppDatabaseSingleton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadActivity extends BaseActivity {

    private static final String WEBHOOK_URL = "https://webhook.site/b197bf6a-861e-4310-87a1-7c4135cb928d";

    private static final int REQUEST_FILE_SELECT = 4;

    private EditText etCI, etFullName, etAddress, etPhone;
    private TextView tvSelectedFiles;
    private ProgressBar progressBar;
    private CoordinatorLayout coordinatorLayout;
    private final List<Uri> selectedFileUris = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);

        coordinatorLayout = findViewById(R.id.coordinatorLayout_upload);
        etCI = findViewById(R.id.etCI_upload);
        etFullName = findViewById(R.id.etFullName_upload);
        etAddress = findViewById(R.id.etAddress_upload);
        etPhone = findViewById(R.id.etPhone_upload);
        tvSelectedFiles = findViewById(R.id.tvSelectedFiles);
        progressBar = findViewById(R.id.progressBar_upload);
        Button btnSelectFiles = findViewById(R.id.btnSelectFiles);
        Button btnUploadZip = findViewById(R.id.btnUploadZip);

        btnSelectFiles.setOnClickListener(v -> selectFiles());
        btnUploadZip.setOnClickListener(v -> uploadFiles());
    }

    private void logEvent(String message, String operationId) {
        executor.execute(() -> {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            LogApp log = new LogApp(timestamp, message, getClass().getSimpleName(), operationId);
            AppDatabase db = AppDatabaseSingleton.getInstance(getApplicationContext());
            db.logDao().insert(log);
        });
    }

    private void selectFiles() {
        logEvent("Abriendo selector de archivos.", null);
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(Intent.createChooser(intent, "Seleccionar archivos"), REQUEST_FILE_SELECT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_FILE_SELECT && resultCode == RESULT_OK) {
            selectedFileUris.clear();
            if (data != null) {
                if (data.getClipData() != null) {
                    for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                        selectedFileUris.add(data.getClipData().getItemAt(i).getUri());
                    }
                } else if (data.getData() != null) {
                    selectedFileUris.add(data.getData());
                }
            }
            logEvent(selectedFileUris.size() + " archivos seleccionados.", null);
            tvSelectedFiles.setText("Archivos seleccionados: " + selectedFileUris.size());
            showSnackbar(selectedFileUris.size() + " archivos seleccionados");
        }
    }

    private void uploadFiles() {
        String operationId = UUID.randomUUID().toString();
        String ci = etCI.getText().toString();
        String fullName = etFullName.getText().toString();
        String address = etAddress.getText().toString();
        String phone = etPhone.getText().toString();

        if (ci.isEmpty() || fullName.isEmpty() || selectedFileUris.isEmpty()) {
            showSnackbar("Complete todos los campos y seleccione al menos un archivo");
            return;
        }

        setLoading(true);
        logEvent("Iniciando subida de archivos para CI: " + ci, operationId);

        try {
            File zipFile = createZipFile(operationId);

            Map<String, String> clientData = new HashMap<>();
            clientData.put("ci", ci);
            clientData.put("nombreCompleto", fullName);
            clientData.put("direccion", address);
            clientData.put("telefono", phone);
            RequestBody jsonBody = RequestBody.create(MediaType.parse("application/json"), new Gson().toJson(clientData));

            RequestBody fileBody = RequestBody.create(MediaType.parse("application/zip"), zipFile);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("zipfile", zipFile.getName(), fileBody);

            ApiClient.getClient().uploadClientWithFiles(WEBHOOK_URL, jsonBody, filePart).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                    setLoading(false);
                    if (response.isSuccessful()) {
                        logEvent("Archivos subidos con éxito para CI: " + ci, operationId);
                        showSnackbar("Archivos subidos con éxito");
                        finish();
                    } else {
                        logEvent("Error en la subida de archivos. Código: " + response.code(), operationId);
                        showSnackbar("Error al subir: " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                    setLoading(false);
                    logEvent("Fallo de conexión al subir archivos: " + t.getMessage(), operationId);
                    showSnackbar("Fallo en la conexión: " + t.getMessage());
                }
            });

        } catch (IOException e) {
            setLoading(false);
            logEvent("Error al crear el archivo ZIP: " + e.getMessage(), operationId);
            showSnackbar("Error al comprimir los archivos");
        }
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    private void showSnackbar(String message) {
        Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG).show();
    }

    private File createZipFile(String operationId) throws IOException {
        logEvent("Creando archivo ZIP.", operationId);
        File zipFile = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "upload.zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            for (Uri fileUri : selectedFileUris) {
                try (InputStream fis = getContentResolver().openInputStream(fileUri)) {
                    String fileName = getFileName(fileUri);
                    zos.putNextEntry(new ZipEntry(fileName));
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                    zos.closeEntry();
                } catch (Exception e) {
                    logEvent("Error al agregar archivo al ZIP: " + fileUri.toString() + ", Error: " + e.getMessage(), operationId);
                }
            }
        }
        return zipFile;
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME));
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }
}
