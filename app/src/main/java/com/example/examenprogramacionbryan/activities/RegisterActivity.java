package com.example.examenprogramacionbryan.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.examenprogramacionbryan.R;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 101;
    private static final int REQUEST_IMAGE_CAPTURE_1 = 1;
    private static final int REQUEST_IMAGE_CAPTURE_2 = 2;
    private static final int REQUEST_IMAGE_CAPTURE_3 = 3;

    private EditText etCI, etFullName, etAddress, etPhone;
    private final List<File> photoFiles = new ArrayList<>();
    private File currentPhotoFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etCI = findViewById(R.id.etCI);
        etFullName = findViewById(R.id.etFullName);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);

        Button btnTakePhoto1 = findViewById(R.id.btnTakePhoto1);
        Button btnTakePhoto2 = findViewById(R.id.btnTakePhoto2);
        Button btnTakePhoto3 = findViewById(R.id.btnTakePhoto3);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnTakePhoto1.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_1));
        btnTakePhoto2.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_2));
        btnTakePhoto3.setOnClickListener(v -> dispatchTakePictureIntent(REQUEST_IMAGE_CAPTURE_3));
        btnSubmit.setOnClickListener(v -> submitForm());

        checkCameraPermission();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        }
    }

    private void dispatchTakePictureIntent(int requestCode) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Se necesita permiso de cámara", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            try {
                currentPhotoFile = createImageFile();
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.example.examenprogramacionbryan.fileprovider",
                        currentPhotoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, requestCode);
            } catch (IOException ex) {
                Log.e("RegisterActivity", "Error creando archivo de imagen", ex);
                Toast.makeText(this, "Error al preparar la cámara", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode >= REQUEST_IMAGE_CAPTURE_1 && requestCode <= REQUEST_IMAGE_CAPTURE_3) && resultCode == RESULT_OK) {
            if (currentPhotoFile != null) {
                photoFiles.add(currentPhotoFile);
                Toast.makeText(this, "Foto " + photoFiles.size() + " capturada", Toast.LENGTH_SHORT).show();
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
        String ci = etCI.getText().toString();
        String fullName = etFullName.getText().toString();
        String address = etAddress.getText().toString();
        String phone = etPhone.getText().toString();

        if (ci.isEmpty() || fullName.isEmpty() || photoFiles.size() < 3) {
            Toast.makeText(this, "Complete todos los campos y tome las 3 fotos", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Formulario listo para enviar", Toast.LENGTH_LONG).show();
        Log.d("RegisterActivity", "CI: " + ci + ", Fotos: " + photoFiles.size());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permiso de cámara concedido", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
