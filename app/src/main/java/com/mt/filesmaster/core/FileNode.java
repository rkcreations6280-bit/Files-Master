package com.mt.filesmaster.core;

/** Kisi bhi storage ya server ki ek file/folder. */
public final class FileNode {
    public final String providerId;
    public final String path;
    public final String name;
    public final boolean directory;
    public final long size;
    public final long modified;

    public FileNode(String providerId, String path, String name, boolean directory,
                    long size, long modified) {
        this.providerId = providerId;
        this.path = path;
        this.name = name;
        this.directory = directory;
        this.size = size;
        this.modified = modified;
    }
}
