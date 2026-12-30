package com.mt.filesmaster.core;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/** Storage access: legacy runtime perms (≤10) ya MANAGE_EXTERNAL_STORAGE (11+). */
public final class PermissionHelper {
    public static final int REQ_LEGACY = 1001;

    private PermissionHelper() {
    }

    public static boolean hasAccess(Activity activity) {
        if (activity == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return Environment.isExternalStorageManager();
            }
            return ContextCompat.checkSelfPermission(activity,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns true if already granted; otherwise starts request and returns false. */
    public static boolean ensureAccess(Activity activity) {
        if (activity == null || activity.isFinishing()) return false;
        if (hasAccess(activity)) return true;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + activity.getPackageName()));
                try {
                    activity.startActivity(intent);
                } catch (Exception e) {
                    try {
                        activity.startActivity(
                                new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                    } catch (Exception e2) {
                        // device supports neither — ignore, UI will show grant button
                    }
                }
                return false;
            }
            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    REQ_LEGACY);
        } catch (Exception ignored) {
        }
        return false;
    }
}
