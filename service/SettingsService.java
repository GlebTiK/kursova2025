package ua.kpi.ftpserver.service;

import ua.kpi.ftpserver.persistence.Database;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SettingsService {

    private final Database database;
    private final LogService logService;

    public SettingsService(Database database, LogService logService) {
        this.database = database;
        this.logService = logService;
    }

    private String get(String key, String defaultValue) {
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT value FROM settings WHERE key = ?")) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("value");
                }
            }
        } catch (SQLException e) {
            logService.log("Settings get(" + key + ") failed: " + e.getMessage());
        }
        return defaultValue;
    }

    private void set(String key, String value) {
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO settings(key, value) VALUES(?, ?) " + "ON CONFLICT(key) DO UPDATE SET value = excluded.value")) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            logService.log("Settings set(" + key + ") failed: " + e.getMessage());
            throw new RuntimeException("Failed to save setting '" + key + "'", e);
        }
    }

    public boolean isAnonymousAllowed() {
        return Boolean.parseBoolean(get("allow_anonymous", "false"));
    }

    public void setAnonymousAllowed(boolean value) {
        set("allow_anonymous", Boolean.toString(value));
    }

    public Path getRootPath(Path defaultRoot) {
        String val = get("root_dir", defaultRoot.toString());
        return Paths.get(val);
    }

    public void setRootPath(Path root) {
        set("root_dir", root.toString());
    }

    public String getDatabasePath() {
        return database.getDbPath();
    }

    public void changeDatabasePath(String newPath) {
        try {
            database.setDbPath(newPath);
            set("db_path", newPath);
            logService.log("Database path changed to: " + newPath);
        } catch (SQLException e) {
            logService.log("Failed to change database path: " + e.getMessage());
            throw new RuntimeException("Failed to change database path", e);
        }
    }

    public int getFtpPort(int defaultPort) {
        String val = get("ftp_port", Integer.toString(defaultPort));
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultPort;
        }
    }

    public void setFtpPort(int port) {
        set("ftp_port", Integer.toString(port));
    }

    public int getMaxConnections(int defaultMax) {
        String val = get("max_connections", Integer.toString(defaultMax));
        try {
            int parsed = Integer.parseInt(val);
            return parsed > 0 ? parsed : defaultMax;
        } catch (NumberFormatException e) {
            return defaultMax;
        }
    }

    public void setMaxConnections(int max) {
        if (max <= 0) {
            max = 1;
        }
        set("max_connections", Integer.toString(max));
    }

    public int getGlobalDownloadLimitKbps(int defaultLimitKbps) {
        String val = get("global_download_limit_kbps", Integer.toString(defaultLimitKbps));
        if (val == null || val.isEmpty()) {
            return defaultLimitKbps;
        }
        try {
            int parsed = Integer.parseInt(val.trim());

            return parsed > 0 ? parsed : 0;
        } catch (NumberFormatException e) {
            return defaultLimitKbps;
        }
    }

    public void setGlobalDownloadLimitKbps(int limitKbps) {
        if (limitKbps <= 0) {
            set("global_download_limit_kbps", "0");
        } else {
            set("global_download_limit_kbps", Integer.toString(limitKbps));
        }
    }

    public int getGlobalUploadLimitKbps(int defaultLimitKbps) {
        String val = get("global_upload_limit_kbps", Integer.toString(defaultLimitKbps));
        if (val == null || val.isEmpty()) {
            return defaultLimitKbps;
        }
        try {
            int parsed = Integer.parseInt(val.trim());
            return parsed > 0 ? parsed : 0;
        } catch (NumberFormatException e) {
            return defaultLimitKbps;
        }
    }

    public void setGlobalUploadLimitKbps(int limitKbps) {
        if (limitKbps <= 0) {
            set("global_upload_limit_kbps", "0");
        } else {
            set("global_upload_limit_kbps", Integer.toString(limitKbps));
        }
    }

}
