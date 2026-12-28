package com.mt.filesmaster.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/** Local, SD, USB, FTP, (baad mein cloud): sab isi se. Calls background thread par. */
public interface StorageProvider {
    String id();

    List<FileNode> list(String path) throws IOException;

    FileNode stat(String path) throws IOException;

    InputStream openInput(FileNode node, long offset) throws IOException;

    OutputStream openOutput(String path) throws IOException;

    void mkdir(String path) throws IOException;

    void rename(FileNode node, String newName) throws IOException;

    void delete(FileNode node) throws IOException;
}
