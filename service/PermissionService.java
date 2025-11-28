package ua.kpi.ftpserver.service;

import ua.kpi.ftpserver.model.PermissionEntry;
import ua.kpi.ftpserver.model.DefaultPermissions;
import ua.kpi.ftpserver.persistence.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PermissionService {

    public static final String PERM_VIEW = "view";
    public static final String PERM_DOWNLOAD = "download";
    public static final String PERM_EDIT = "edit";

    public static final String DEFAULT_OWNER_USERNAME = "__DEFAULT_OWNER__";
    public static final String DEFAULT_OTHERS_USERNAME = "__DEFAULT_OTHERS__";
    public static final String DEFAULT_TEMPLATE_PATH = "*";

    private final Database database;

    public PermissionService(Database database) {
        this.database = database;
    }

    public PermissionEntry getPermission(String username, String path, String permission) {
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT username,path,permission,allowed " + "FROM permissions WHERE username = ? AND path = ? AND permission = ?")) {
            ps.setString(1, username);
            ps.setString(2, path);
            ps.setString(3, permission);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapEntry(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load permission for user " + username + " and path " + path + " and permission " + permission, e);
        }
        return null;
    }

    public void savePermission(PermissionEntry entry) {
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO permissions(username,path,permission,allowed) " + "VALUES(?,?,?,?) " + "ON CONFLICT(username,path,permission) DO UPDATE SET " + "allowed = excluded.allowed")) {
            ps.setString(1, entry.getUsername());
            ps.setString(2, entry.getPath());
            ps.setString(3, entry.getPermission());
            ps.setInt(4, entry.isAllowed() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save permission for user " + entry.getUsername() + " and path " + entry.getPath() + " and permission " + entry.getPermission(), e);
        }
    }

    private PermissionEntry mapEntry(ResultSet rs) throws SQLException {
        String username = rs.getString("username");
        String path = rs.getString("path");
        String permission = rs.getString("permission");
        boolean allowed = rs.getInt("allowed") != 0;
        return new PermissionEntry(username, path, permission, allowed);
    }

    private Boolean checkPermission(String username, String path, String perm) {
        PermissionEntry entry = getPermission(username, path, perm);
        if (entry == null) {
            return null;
        }
        return entry.isAllowed();
    }

    public Boolean checkFileView(String username, String path) {
        return checkPermission(username, path, PERM_VIEW);
    }

    public Boolean checkFileDownload(String username, String path) {
        return checkPermission(username, path, PERM_DOWNLOAD);
    }

    public Boolean checkFileEdit(String username, String path) {
        return checkPermission(username, path, PERM_EDIT);
    }

    public Boolean checkFolderList(String username, String path) {
        return checkPermission(username, path, PERM_DOWNLOAD);
    }

    public Boolean checkFolderCreate(String username, String path) {
        return checkPermission(username, path, PERM_EDIT);
    }

    public Boolean checkFolderDelete(String username, String path) {
        return checkPermission(username, path, PERM_EDIT);
    }

    public DefaultPermissions loadDefaultPermissions() {
        DefaultPermissions dp = new DefaultPermissions();

        dp.setOwnerView(readDefault(DEFAULT_OWNER_USERNAME, PERM_VIEW, true));
        dp.setOwnerDownload(readDefault(DEFAULT_OWNER_USERNAME, PERM_DOWNLOAD, true));
        dp.setOwnerEdit(readDefault(DEFAULT_OWNER_USERNAME, PERM_EDIT, true));

        dp.setOthersView(readDefault(DEFAULT_OTHERS_USERNAME, PERM_VIEW, true));
        dp.setOthersDownload(readDefault(DEFAULT_OTHERS_USERNAME, PERM_DOWNLOAD, true));
        dp.setOthersEdit(readDefault(DEFAULT_OTHERS_USERNAME, PERM_EDIT, false));

        return dp;
    }

    private boolean readDefault(String username, String permission, boolean fallback) {
        PermissionEntry e = getPermission(username, DEFAULT_TEMPLATE_PATH, permission);
        if (e == null) {
            return fallback;
        }
        return e.isAllowed();
    }

    public void saveDefaultPermissions(DefaultPermissions dp) {
        savePermission(new PermissionEntry(DEFAULT_OWNER_USERNAME, DEFAULT_TEMPLATE_PATH, PERM_VIEW, dp.isOwnerView()));
        savePermission(new PermissionEntry(DEFAULT_OWNER_USERNAME, DEFAULT_TEMPLATE_PATH, PERM_DOWNLOAD, dp.isOwnerDownload()));
        savePermission(new PermissionEntry(DEFAULT_OWNER_USERNAME, DEFAULT_TEMPLATE_PATH, PERM_EDIT, dp.isOwnerEdit()));

        savePermission(new PermissionEntry(DEFAULT_OTHERS_USERNAME, DEFAULT_TEMPLATE_PATH, PERM_VIEW, dp.isOthersView()));
        savePermission(new PermissionEntry(DEFAULT_OTHERS_USERNAME, DEFAULT_TEMPLATE_PATH, PERM_DOWNLOAD, dp.isOthersDownload()));
        savePermission(new PermissionEntry(DEFAULT_OTHERS_USERNAME, DEFAULT_TEMPLATE_PATH, PERM_EDIT, dp.isOthersEdit()));
    }
}
