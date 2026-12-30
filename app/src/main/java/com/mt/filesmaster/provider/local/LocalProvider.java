package com.mt.filesmaster.provider.local;

import android.os.Environment;
import com.mt.filesmaster.core.FileNode;
import com.mt.filesmaster.core.StorageProvider;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Primary external storage (internal shared). java.io.File sirf yahan. */
public final class LocalProvider implements StorageProvider {
    public static final String ID = "local";

    @Override
    public String id() {
        return ID;
    }

    /** Root path for this provider (absolute). */
    public String rootPath() {
        File dir = Environment.getExternalStorageDirectory();
        return dir != null ? dir.getAbsolutePath() : "/";
    }

    public long totalBytes() {
        File dir = Environment.getExternalStorageDirectory();
        return dir != null ? dir.getTotalSpace() : 0L;
    }

    public long freeBytes() {
        File dir = Environment.getExternalStorageDirectory();
        return dir != null ? dir.getFreeSpace() : 0L;
    }

    @Override
    public List<FileNode> list(String path) throws IOException {
        File dir = resolve(path);
        if (!dir.exists()) throw new IOException("Not found: " + path);
        if (!dir.isDirectory()) throw new IOException("Not a directory: " + path);
        File[] files = dir.listFiles();
        if (files == null) throw new IOException("Cannot list: " + path);

        List<FileNode> nodes = new ArrayList<>(files.length);
        for (File f : files) {
            nodes.add(toNode(f));
        }
        Collections.sort(nodes, COMPARATOR);
        return nodes;
    }

    @Override
    public FileNode stat(String path) throws IOException {
        File f = resolve(path);
        if (!f.exists()) throw new IOException("Not found: " + path);
        return toNode(f);
    }

    @Override
    public InputStream openInput(FileNode node, long offset) throws IOException {
        FileInputStream in = new FileInputStream(resolve(node.path));
        if (offset > 0) {
            long skipped = in.skip(offset);
            if (skipped < offset) {
                in.close();
                throw new IOException("Skip failed");
            }
        }
        return in;
    }

    @Override
    public OutputStream openOutput(String path) throws IOException {
        File f = resolve(path);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Cannot create parent: " + path);
        }
        return new FileOutputStream(f);
    }

    @Override
    public void mkdir(String path) throws IOException {
        File f = resolve(path);
        if (f.exists()) {
            if (!f.isDirectory()) throw new IOException("Exists as file: " + path);
            return;
        }
        if (!f.mkdirs()) throw new IOException("mkdir failed: " + path);
    }

    @Override
    public void rename(FileNode node, String newName) throws IOException {
        File src = resolve(node.path);
        File dst = new File(src.getParentFile(), newName);
        if (dst.exists()) throw new IOException("Already exists: " + newName);
        if (!src.renameTo(dst)) throw new IOException("Rename failed");
    }

    @Override
    public void delete(FileNode node) throws IOException {
        File f = resolve(node.path);
        deleteRecursive(f);
    }

    private void deleteRecursive(File f) throws IOException {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        if (!f.delete() && f.exists()) {
            throw new IOException("Delete failed: " + f.getAbsolutePath());
        }
    }

    private File resolve(String path) {
        if (path == null || path.isEmpty() || "/".equals(path)) {
            return new File(rootPath());
        }
        File f = new File(path);
        if (f.isAbsolute()) return f;
        return new File(rootPath(), path);
    }

    private FileNode toNode(File f) {
        return new FileNode(
                ID,
                f.getAbsolutePath(),
                f.getName(),
                f.isDirectory(),
                f.isDirectory() ? 0L : f.length(),
                f.lastModified());
    }

    private static final Comparator<FileNode> COMPARATOR = new Comparator<FileNode>() {
        @Override
        public int compare(FileNode a, FileNode b) {
            if (a.directory != b.directory) return a.directory ? -1 : 1;
            return a.name.compareToIgnoreCase(b.name);
        }
    };
}
