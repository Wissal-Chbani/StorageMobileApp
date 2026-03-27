package com.example.photoapplication.externalstorage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.photoapplication.R;

public class ExternalMainActivity extends AppCompatActivity {

    private ImageView imageViewExternalMain;
    private Button buttonOpenExternalStorage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_external_main);

        // Lier les composants du XML
        imageViewExternalMain = findViewById(R.id.imageViewExternalMain);
        buttonOpenExternalStorage = findViewById(R.id.buttonOpenExternalStorage);

        // Bouton → ouvre ExternalStorageActivity
        buttonOpenExternalStorage.setOnClickListener(v -> {
            Intent intent = new Intent(ExternalMainActivity.this, ExternalStorageActivity.class);
            startActivity(intent);
        });

        // Gestion des bords (EdgeToEdge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}