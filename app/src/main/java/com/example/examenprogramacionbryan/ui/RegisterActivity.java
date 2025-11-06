package com.example.examenprogramacionbryan.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.examenprogramacionbryan.R;
import com.example.examenprogramacionbryan.database.AppDatabase;
import com.example.examenprogramacionbryan.database.LogApp;
import com.example.examenprogramacionbryan.network.ApiClient;
import com.example.examenprogramacionbryan.worker.AppDatabaseSingleton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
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

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends BaseActivity {

    private static final String WEBHOOK_URL = "https://webhook.site/b197bf6a-861e-4310-87a1-7c4135cb928d";

    private static final int REQUEST_CAMERA_PERMISSION = 101;
    private static final int REQUEST_IMAGE_CAPTURE_1 = 1;
    private static final int REQUEST_IMAGE_CAPTURE_2 = 2;
    private static final int REQUEST_IMAGE_CAPTURE_3 = 3;

    private EditText etCI, etFullName, etAddress, etPhone;
    private ImageView ivPreview1, ivPreview2, ivPreview3;
    private ProgressBar progressBar;
    private CoordinatorLayout coordinatorLayout;
    private final List<File> photoFiles = new ArrayList<>();
    private File currentPhotoFile;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        coordinatorLayout = findViewById(R.id.coordinatorLayout);
        etCI = findViewById(R.id.etCI);
        etFullName = findViewById(R.id.etFullName);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        ivPreview1 = findViewById(R.id.ivPreview1);
        ivPreview2 = findViewById(R.id.ivPreview2);
        ivPreview3 = findViewById(R.id.ivPreview3);
        progressBar = findViewById(R.id.progressBar);

        Button btnTakePhoto1 = findViewById(R.id.btnTakePhoto1);
        Button btnTakePhoto2 = findViewById(R.id.btnTakePhoto2);
        Button btnTakePhoto3 = findViewById(R.id.btnTakePhoto3);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        ivPreview1.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_1));
        ivPreview2.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_2));
        ivPreview3.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_3));

        btnTakePhoto1.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_1));
        btnTakePhoto2.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_2));
        btnTakePhoto3.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_3));

        btnSubmit.setOnClickListener(v -> submitForm());

        checkCameraPermission();
    }

    private void logEvent(String message, String operationId) {
        executor.execute(() -> {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            LogApp log = new LogApp(timestamp, message, getClass().getSimpleName(), operationId);
            AppDatabase db = AppDatabaseSingleton.getInstance(getApplicationContext());
            db.logDao().insert(log);
        });
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        }
    }

    private void dispatchTakePictureIntent(int requestCode) {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            try {
                currentPhotoFile = createImageFile();
                Uri photoURI = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", currentPhotoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, requestCode);
            } catch (IOException ex) {
                logEvent("Error al crear archivo de imagen: " + ex.getMessage(), null);
                showSnackbar("Error al preparar la cámara");
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode >= REQUEST_IMAGE_CAPTURE_1 && requestCode <= REQUEST_IMAGE_CAPTURE_3) && resultCode == RESULT_OK) {
            if (currentPhotoFile != null) {
                photoFiles.add(currentPhotoFile);
                logEvent("Foto " + photoFiles.size() + " capturada exitosamente.", null);
                showSnackbar("Foto " + photoFiles.size() + " capturada");

                ImageView targetImageView = null;
                if (requestCode == REQUEST_IMAGE_CAPTURE_1) targetImageView = ivPreview1;
                if (requestCode == REQUEST_IMAGE_CAPTURE_2) targetImageView = ivPreview2;
                if (requestCode == REQUEST_IMAGE_CAPTURE_3) targetImageView = ivPreview3;

                if (targetImageView != null) {
                    targetImageView.setImageURI(Uri.fromFile(currentPhotoFile));
                }
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void submitForm() {
        String operationId = UUID.randomUUID().toString();
        String ci = etCI.getText().toString();
        String fullName = etFullName.getText().toString();

        if (ci.isEmpty() || fullName.isEmpty() || photoFiles.size() < 3) {
            showSnackbar("Complete todos los campos y tome las 3 fotos");
            return;
        }

        setLoading(true);
        logEvent("Iniciando envío de formulario de registro para CI: " + ci, operationId);

        Map<String, String> clientData = new HashMap<>();
        clientData.put("ci", ci);
        clientData.put("nombreCompleto", fullName);
        clientData.put("direccion", etAddress.getText().toString());
        clientData.put("telefono", etPhone.getText().toString());
        
        RequestBody jsonBody = RequestBody.create(MediaType.parse("application/json"), new Gson().toJson(clientData));

        List<MultipartBody.Part> photoParts = new ArrayList<>();
        String[] photoNames = {"fotoCasa1", "fotoCasa2", "fotoCasa3"};
        for (int i = 0; i < photoFiles.size(); i++) {
            RequestBody photoBody = RequestBody.create(MediaType.parse("image/jpeg"), photoFiles.get(i));
            photoParts.add(MultipartBody.Part.createFormData(photoNames[i], photoFiles.get(i).getName(), photoBody));
        }

        ApiClient.getClient().uploadClientData(WEBHOOK_URL, jsonBody, photoParts).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    logEvent("Registro enviado con éxito para CI: " + ci, operationId);
                    showSnackbar("Datos enviados con éxito");
                    finish();
                } else {
                    logEvent("Error en el envío del registro. Código: " + response.code(), operationId);
                    showSnackbar("Error en el envío: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                setLoading(false);
                logEvent("Fallo de conexión al enviar registro: " + t.getMessage(), operationId);
                showSnackbar("Fallo en la conexión: " + t.getMessage());
            }
        });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    private void showSnackbar(String message) {
        Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                logEvent("Permiso de cámara denegado por el usuario.", null);
                showSnackbar("Permiso de cámara denegado");
            }
        }
    }
}
