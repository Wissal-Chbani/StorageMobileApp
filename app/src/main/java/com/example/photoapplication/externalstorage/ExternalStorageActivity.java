package com.example.photoapplication.externalstorage;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.os.Build;
import android.provider.MediaStore;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.photoapplication.R;
import com.example.photoapplication.StorageUtils;

import java.io.File;
import java.io.IOException;

public class ExternalStorageActivity extends AppCompatActivity {

    private File photoFile;
    private Uri photoUri;
    private ImageView imageViewExternalPhoto;
    private Button buttonTakeExternalPhoto;

    private Bitmap imageBitmap;
    private Bitmap thumbnailBitmap;

    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_external_storage);

        imageViewExternalPhoto = findViewById(R.id.imageViewExternalPhoto);
        buttonTakeExternalPhoto = findViewById(R.id.buttonTakeExternalPhoto);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (!StorageUtils.isExternalStorageWritable()) {
            return;
        }

        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        try {
            photoFile = StorageUtils.createFile(storageDir, "images");
            android.widget.Toast.makeText(this, "createFile OK", android.widget.Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
        }

        photoUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                photoFile
        );
        android.widget.Toast.makeText(this, photoFile.getAbsolutePath(), android.widget.Toast.LENGTH_LONG).show();

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        try {
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                                imageBitmap = MediaStore.Images.Media.getBitmap(
                                        this.getContentResolver(),
                                        photoUri
                                );
                            } else {
                                imageBitmap = ImageDecoder.decodeBitmap(
                                        ImageDecoder.createSource(this.getContentResolver(), photoUri)
                                );
                            }

                            if (imageBitmap != null) {
                                thumbnailBitmap = ThumbnailUtils.extractThumbnail(imageBitmap, 200, 200);
                                imageViewExternalPhoto.setImageBitmap(thumbnailBitmap);
                            }

                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
        );

        buttonTakeExternalPhoto.setOnClickListener(v -> {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            cameraLauncher.launch(cameraIntent);
        });

        Log.d("PHOTO_PATH", photoFile.getAbsolutePath());
        Log.d("TEST", "onCreate exécuté");
    }
}