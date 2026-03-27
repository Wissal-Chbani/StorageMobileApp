package com.example.photoapplication;

import android.os.Environment;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class StorageUtils {

    public static File createFile(File storageDir, String folderName) throws IOException {

        // 1. Créer un nom unique
        String fileName = createUniqueFileName();

        // 2. Créer le dossier si nécessaire
        File picturesDir = new File(storageDir, folderName);
        if (!picturesDir.exists()) {
            picturesDir.mkdir();
        }

        // 3. Créer le fichier .jpg
        File file = File.createTempFile(
                fileName,
                ".jpg",
                picturesDir
        );

        return file;
    }

    private static String createUniqueFileName() {

        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        return "JPEG_" + timeStamp + "_";
    }

    // Checks if a volume containing external storage is available for read and write.
    public static boolean isExternalStorageWritable() {
        return Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED);
    }
}