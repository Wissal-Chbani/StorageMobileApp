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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class InternalStorageActivity extends AppCompatActivity {
    private ImageView imageViewInternalPhoto;
    private Button buttonTakeInternalPhoto;
    private Button buttonSaveThumbnail;
    private Button buttonCancelInternal;

    // Pour stocker la vignette
    private Bitmap thumbnailBitmap;

    // Launcher caméra
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_internal_storage);

        imageViewInternalPhoto = findViewById(R.id.imageViewInternalPhoto);
        buttonTakeInternalPhoto = findViewById(R.id.buttonTakeInternalPhoto);
        buttonSaveThumbnail = findViewById(R.id.buttonSaveThumbnail);
        buttonCancelInternal = findViewById(R.id.buttonCancelInternal);

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();

                        if (extras != null) {
                            thumbnailBitmap = (Bitmap) extras.get("data");

                            if (thumbnailBitmap != null) {
                                imageViewInternalPhoto.setImageBitmap(thumbnailBitmap);
                            }
                        }
                    }
                }
        );

        buttonTakeInternalPhoto.setOnClickListener(v -> {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(cameraIntent);
        });

        buttonSaveThumbnail.setOnClickListener(v -> {

            if (thumbnailBitmap == null) {
                return;
            }

            try {
                // 1. Créer le fichier dans le stockage interne
                File thumbnailFile = StorageUtils.createFile(getFilesDir(), "thumbnails");

                // 2. Ouvrir un flux vers ce fichier
                FileOutputStream fos = new FileOutputStream(thumbnailFile);

                // 3. Écrire le Bitmap dans le fichier (format JPEG)
                thumbnailBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);

                // 4. Finaliser l’écriture
                fos.flush();
                fos.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        buttonCancelInternal.setOnClickListener(v -> {
            finish();
        });
    }
}
