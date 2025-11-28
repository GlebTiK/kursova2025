package ua.kpi.ftpserver.model;

import java.nio.file.Path;

public class User {

    private final String username;
    private final String password;
    private final boolean admin;
    private final Path homeDirectory;

    private final int downloadLimitKbps;
    private final int uploadLimitKbps;

    public User(String username, String password, boolean admin, Path homeDirectory) {
        this(username, password, admin, homeDirectory, 0, 0);
    }

    public User(String username, String password, boolean admin, Path homeDirectory, int downloadLimitKbps, int uploadLimitKbps) {
        this.username = username;
        this.password = password;
        this.admin = admin;
        this.homeDirectory = homeDirectory;
        this.downloadLimitKbps = downloadLimitKbps;
        this.uploadLimitKbps = uploadLimitKbps;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public boolean isAdmin() {
        return admin;
    }

    public Path getHomeDirectory() {
        return homeDirectory;
    }

    public int getDownloadLimitKbps() {
        return downloadLimitKbps;
    }

    public int getUploadLimitKbps() {
        return uploadLimitKbps;
    }
}
