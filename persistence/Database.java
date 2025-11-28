package ua.kpi.ftpserver.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private String dbPath;
    private Connection connection;

    public Database(String dbPath) {
        this.dbPath = dbPath;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            open();
        }
        return connection;
    }

    private void open() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ignored) {

        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        initSchema(connection);
    }

    private void initSchema(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users (" + "username TEXT PRIMARY KEY," + "password TEXT NOT NULL," + "admin INTEGER NOT NULL," + "home_dir TEXT NOT NULL," + "download_limit_kbps INTEGER NOT NULL DEFAULT 0," + "upload_limit_kbps INTEGER NOT NULL DEFAULT 0" + ")");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS settings (" + "key TEXT PRIMARY KEY," + "value TEXT" + ")");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS permissions (" + "username TEXT NOT NULL," + "path TEXT NOT NULL," + "permission TEXT NOT NULL," + "allowed BOOLEAN NOT NULL," + "PRIMARY KEY (username, path, permission)" + ")");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS login_events (" + "id INTEGER PRIMARY KEY AUTOINCREMENT," + "username TEXT NOT NULL," + "login_time TEXT NOT NULL" + ")");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS file_owners (" + "username TEXT NOT NULL," + "path TEXT NOT NULL," + "PRIMARY KEY (username, path)" + ")");

            try {
                st.executeUpdate("ALTER TABLE users ADD COLUMN download_limit_kbps INTEGER NOT NULL DEFAULT 0");
            } catch (SQLException ignored) {

            }
            try {
                st.executeUpdate("ALTER TABLE users ADD COLUMN upload_limit_kbps INTEGER NOT NULL DEFAULT 0");
            } catch (SQLException ignored) {

            }
        }
    }

    public synchronized void setDbPath(String newPath) throws SQLException {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
            connection = null;
        }
        this.dbPath = newPath;
        open();
    }

    public synchronized String getDbPath() {
        return dbPath;
    }

    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
            connection = null;
        }
    }
}