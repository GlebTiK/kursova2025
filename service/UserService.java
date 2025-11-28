package ua.kpi.ftpserver.service;

import ua.kpi.ftpserver.model.User;
import ua.kpi.ftpserver.model.LoginEvent;
import ua.kpi.ftpserver.persistence.Database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class UserService {

    private final Database database;
    private final FileSystemService fsService;
    private final LogService logService;
    private final SettingsService settingsService;

    public UserService(Database database, FileSystemService fsService, LogService logService, SettingsService settingsService) {
        this.database = database;
        this.fsService = fsService;
        this.logService = logService;
        this.settingsService = settingsService;
    }

    public void initDefaultAdmin() {
        if (countUsers() == 0) {
            Path home = fsService.getRoot().resolve("admin");
            try {
                Files.createDirectories(home);
            } catch (Exception ignored) {
            }
            addOrUpdateUser("admin", "admin", true, home);
            logService.log("Created default admin user: admin/admin");
        }
    }

    private int countUsers() {
        try (Connection c = database.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logService.log("countUsers failed: " + e.getMessage());
        }
        return 0;
    }

    private boolean isAnonymous(String username) {
        return "anonymous".equalsIgnoreCase(username);
    }

    public boolean userExists(String username) {
        if (isAnonymous(username)) {
            return settingsService.isAnonymousAllowed();
        }
        return findByUsername(username) != null;
    }

    public User authenticate(String username, String password) {
        if (isAnonymous(username) && settingsService.isAnonymousAllowed()) {
            Path home = fsService.getRoot().resolve("anonymous");
            try {
                Files.createDirectories(home);
            } catch (Exception ignored) {
            }
            return new User("anonymous", "", false, home);
        }
        User u = findByUsername(username);
        if (u == null) return null;
        return Objects.equals(u.getPassword(), password) ? u : null;
    }

    public List<User> listUsers() {
        List<User> result = new ArrayList<>();
        try (Connection c = database.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT username,password,admin,home_dir,download_limit_kbps,upload_limit_kbps FROM users ORDER BY username")) {
            while (rs.next()) {
                result.add(mapUser(rs));
            }
        } catch (SQLException e) {
            logService.log("listUsers failed: " + e.getMessage());
        }
        return result;
    }

    public User findByUsername(String username) {
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT username,password,admin,home_dir,download_limit_kbps,upload_limit_kbps FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            logService.log("findByUsername failed: " + e.getMessage());
        }
        return null;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        String name = rs.getString("username");
        String pass = rs.getString("password");
        boolean admin = rs.getInt("admin") != 0;
        Path home = Path.of(rs.getString("home_dir"));

        Integer downloadLimit = null;
        Integer uploadLimit = null;
        Object dlObj = null;
        Object ulObj = null;
        try {
            dlObj = rs.getObject("download_limit_kbps");
            ulObj = rs.getObject("upload_limit_kbps");
        } catch (SQLException e) {

        }

        if (dlObj instanceof Number) {
            downloadLimit = ((Number) dlObj).intValue();
        } else if (dlObj != null) {
            try {
                downloadLimit = Integer.parseInt(dlObj.toString().trim());
            } catch (NumberFormatException ignore) {
            }
        }

        if (ulObj instanceof Number) {
            uploadLimit = ((Number) ulObj).intValue();
        } else if (ulObj != null) {
            try {
                uploadLimit = Integer.parseInt(ulObj.toString().trim());
            } catch (NumberFormatException ignore) {
            }
        }

        int downloadLimitValue = (downloadLimit == null ? -1 : downloadLimit);
        int uploadLimitValue = (uploadLimit == null ? -1 : uploadLimit);

        return new User(name, pass, admin, home, downloadLimitValue, uploadLimitValue);
    }

    public void addOrUpdateUser(String username, String password, boolean admin, Path home) {

        addOrUpdateUser(username, password, admin, home, 0, 0);
    }

    public void addOrUpdateUser(String username, String password, boolean admin, Path home, int downloadLimitKbps, int uploadLimitKbps) {
        try {
            Files.createDirectories(home);
        } catch (Exception ignored) {

        }
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO users(username,password,admin,home_dir,download_limit_kbps,upload_limit_kbps) VALUES(?,?,?,?,?,?) " + "ON CONFLICT(username) DO UPDATE SET " + "password = excluded.password, " + "admin = excluded.admin, " + "home_dir = excluded.home_dir, " + "download_limit_kbps = excluded.download_limit_kbps, " + "upload_limit_kbps = excluded.upload_limit_kbps")) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setInt(3, admin ? 1 : 0);
            ps.setString(4, home.toString());
            ps.setInt(5, downloadLimitKbps);
            ps.setInt(6, uploadLimitKbps);
            ps.executeUpdate();
            logService.log("User saved: " + username);
        } catch (SQLException e) {
            logService.log("addOrUpdateUser failed: " + e.getMessage());
            throw new RuntimeException("Failed to save user " + username, e);
        }
    }

    public void logSuccessfulLogin(String username) {
        if (username == null) {
            return;
        }
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO login_events(username, login_time) VALUES (?, datetime('now'))")) {
            ps.setString(1, username);
            ps.executeUpdate();
            logService.log("User logged in: " + username);
        } catch (SQLException e) {
            logService.log("logSuccessfulLogin failed: " + e.getMessage());
        }
    }

    public void deleteUser(String username) {
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE username = ?")) {
            ps.setString(1, username);
            ps.executeUpdate();
            logService.log("User deleted: " + username);
        } catch (SQLException e) {
            logService.log("deleteUser failed: " + e.getMessage());
            throw new RuntimeException("Failed to delete user " + username, e);
        }
    }

    public List<LoginEvent> getLoginEvents() {
        List<LoginEvent> result = new ArrayList<>();
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT username, login_time FROM login_events ORDER BY id DESC LIMIT 500")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String username = rs.getString("username");
                    String loginTime = rs.getString("login_time");
                    result.add(new LoginEvent(username, loginTime));
                }
            }
        } catch (SQLException e) {
            logService.log("getLoginEvents failed: " + e.getMessage());
        }
        return result;
    }
}
