package ua.kpi.ftpserver.model;

public class PermissionEntry {

    private final String username;
    private final String path;
    private final String permission;
    private final boolean allowed;

    public PermissionEntry(String username, String path, String permission, boolean allowed) {
        this.username = username;
        this.path = path;
        this.permission = permission;
        this.allowed = allowed;
    }

    public String getUsername() {
        return username;
    }

    public String getPath() {
        return path;
    }

    public String getPermission() {
        return permission;
    }

    public boolean isAllowed() {
        return allowed;
    }
}
