package com.mt.filesmaster.core;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Primary + removable volumes. */
public final class StorageVolumes {
    public static final class Volume {
        public final String id;
        public final String label;
        public final String path;
        public final boolean removable;
        public final long totalBytes;
        public final long freeBytes;

        public Volume(String id, String label, String path, boolean removable,
                      long totalBytes, long freeBytes) {
            this.id = id;
            this.label = label;
            this.path = path;
            this.removable = removable;
            this.totalBytes = totalBytes;
            this.freeBytes = freeBytes;
        }

        public long usedBytes() {
            return Math.max(0, totalBytes - freeBytes);
        }

        public int usedPercent() {
            return totalBytes > 0 ? (int) (usedBytes() * 100 / totalBytes) : 0;
        }
    }

    private StorageVolumes() {
    }

    public static List<Volume> list(Context context) {
        List<Volume> out = new ArrayList<>();
        StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
        if (sm == null) {
            File primary = Environment.getExternalStorageDirectory();
            if (primary != null) {
                out.add(new Volume("primary", "Internal Storage", primary.getAbsolutePath(),
                        false, primary.getTotalSpace(), primary.getFreeSpace()));
            }
            return out;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            List<StorageVolume> volumes = sm.getStorageVolumes();
            int i = 0;
            for (StorageVolume v : volumes) {
                File dir = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    dir = v.getDirectory();
                }
                if (dir == null || !dir.exists()) continue;
                boolean removable = v.isRemovable();
                String label = v.getDescription(context);
                if (label == null || label.isEmpty()) {
                    label = removable ? "SD Card" : "Internal Storage";
                }
                String id = removable ? "sd" + i : "primary";
                out.add(new Volume(id, label, dir.getAbsolutePath(), removable,
                        dir.getTotalSpace(), dir.getFreeSpace()));
                i++;
            }
        }

        if (out.isEmpty()) {
            File primary = Environment.getExternalStorageDirectory();
            if (primary != null) {
                out.add(new Volume("primary", "Internal Storage", primary.getAbsolutePath(),
                        false, primary.getTotalSpace(), primary.getFreeSpace()));
            }
        }
        return out;
    }

    public static Volume primary(Context context) {
        for (Volume v : list(context)) {
            if (!v.removable) return v;
        }
        List<Volume> all = list(context);
        return all.isEmpty() ? null : all.get(0);
    }

    public static Volume sdCard(Context context) {
        for (Volume v : list(context)) {
            if (v.removable) return v;
        }
        return null;
    }
}
