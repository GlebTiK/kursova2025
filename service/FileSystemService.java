package ua.kpi.ftpserver.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileSystemService {

    private Path root;

    public FileSystemService(Path root) {
        this.root = root.toAbsolutePath().normalize();
    }

    public synchronized Path getRoot() {
        return root;
    }

    public synchronized void setRoot(Path newRoot) {
        this.root = newRoot.toAbsolutePath().normalize();
    }

    public void initRoot() {
        try {
            if (!Files.exists(root)) {
                Files.createDirectories(root);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to init FTP root " + root, e);
        }
    }

    public boolean isDirectoryWithinRoot(Path dir) {
        try {
            Path normalized = dir.toAbsolutePath().normalize();
            return normalized.startsWith(root) && Files.isDirectory(normalized);
        } catch (Exception e) {
            return false;
        }
    }

    public Path resolvePath(Path base, String arg) {
        Path candidate;
        if (arg == null || arg.isBlank()) {
            candidate = base;
        } else if (arg.startsWith("/")) {
            candidate = root.resolve(arg.substring(1));
        } else {
            Path argPath = Paths.get(arg);
            if (argPath.isAbsolute()) {
                candidate = argPath;
            } else {
                candidate = base.resolve(arg);
            }
        }
        candidate = candidate.toAbsolutePath().normalize();
        if (!candidate.startsWith(root)) {
            return root;
        }
        return candidate;
    }

    public String toUnixRelative(Path path) {

        Path abs = path.toAbsolutePath().normalize();

        if (!abs.startsWith(root)) {
            throw new IllegalArgumentException("Path is outside of FTP root: " + abs);
        }

        Path rel = root.relativize(abs);

        if (rel.getNameCount() == 0) {
            return "/";
        }

        String unix = rel.toString().replace(File.separatorChar, '/');

        return "/" + unix;
    }

}
