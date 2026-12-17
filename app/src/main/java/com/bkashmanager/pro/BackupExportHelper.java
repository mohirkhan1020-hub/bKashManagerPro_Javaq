package com.bkashmanager.pro;

import android.content.Context;
import android.os.Environment;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BackupExportHelper {

    public static File exportJsonBackup(Context context, PrefsManager prefs) throws Exception {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File folder = new File(downloads, "bKashManagerBackups");
        if (!folder.exists() && !folder.mkdirs()) {
            folder = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        }
        File outFile = new File(folder, "bkash_backup_" + stamp + ".json");
        String jsonText = prefs.exportAllAsJson().toString(2);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(jsonText.getBytes(StandardCharsets.UTF_8));
        }
        prefs.addLog("EXPORT_BACKUP", "Admin/User", "Exported JSON to " + outFile.getName(), stamp);
        return outFile;
    }

    public static String readFileText(File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }
}
