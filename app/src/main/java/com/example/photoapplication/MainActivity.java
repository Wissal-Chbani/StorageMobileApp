package com.example.photoapplication;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private ImageView imageViewPhoto;
    private Button buttonTakePhoto;
    private Button buttonOpenInternalStorage;
    private Button buttonOpenExternalMain;

    // Pour stocker la vignette renvoyée par la caméra
    private Bitmap thumbnailBitmap;

    // Launcher moderne pour ouvrir la caméra et récupérer le résultat
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        imageViewPhoto = findViewById(R.id.imageViewPhoto);
        buttonTakePhoto = findViewById(R.id.buttonTakePhoto);
        buttonOpenInternalStorage = findViewById(R.id.buttonOpenInternalStorage);
        buttonOpenExternalMain = findViewById(R.id.buttonOpenExternalMain);

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();

                        if (extras != null) {
                            thumbnailBitmap = (Bitmap) extras.get("data");

                            if (thumbnailBitmap != null) {
                                imageViewPhoto.setImageBitmap(thumbnailBitmap);
                            }
                        }
                    }
                }
        );

        buttonTakePhoto.setOnClickListener(v -> {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(cameraIntent);
        });

        buttonOpenInternalStorage.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InternalStorageActivity.class);
            startActivity(intent);
        });

        buttonOpenExternalMain.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, com.example.photoapplication.externalstorage.ExternalMainActivity.class);
            startActivity(intent);
        });

        if (savedInstanceState != null) {
            thumbnailBitmap = savedInstanceState.getParcelable("thumbnailBitmap");

            if (thumbnailBitmap != null) {
                imageViewPhoto.setImageBitmap(thumbnailBitmap);
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelable("thumbnailBitmap", thumbnailBitmap);
    }
}