package ua.kpi.ftpserver.core.session;

import ua.kpi.ftpserver.core.FtpServer;
import ua.kpi.ftpserver.model.User;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.service.FileSystemService;
import ua.kpi.ftpserver.service.LogService;
import ua.kpi.ftpserver.service.PermissionService;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Session {

    private final PermissionService permissionService;
    private final FtpServer server;
    private final SocketWrapper socket;
    private final FileSystemService fsService;
    private final LogService logService;

    private boolean authenticated = false;
    private String pendingUser;
    private User user;
    private Path currentDir;
    private Path renameFrom;
    private TransferType transferType = TransferType.ASCII;

    private String activeDataHost;
    private int activeDataPort = -1;
    private String activeDataAf;

    private ServerSocket passiveServerSocket;

    public Session(Socket socket, FileSystemService fsService, LogService logService, PermissionService permissionService, FtpServer server) throws IOException {
        this.permissionService = permissionService;
        this.server = server;
        this.socket = new SocketWrapper(socket);
        this.fsService = fsService;
        this.logService = logService;
        this.currentDir = fsService.getRoot();
    }

    public void send(Response response) throws IOException {
        String text = response.toString();
        socket.getWriter().write(text);
        socket.getWriter().flush();
        logService.log(">> " + text.replaceAll("\r?\n", " "));
    }

    public String readLine() throws IOException {
        String line = socket.getReader().readLine();
        if (line != null) {
            logService.log("<< " + line);
        }
        return line;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public String getPendingUser() {
        return pendingUser;
    }

    public void setPendingUser(String pendingUser) {
        this.pendingUser = pendingUser;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Path getCurrentDir() {
        return currentDir;
    }

    public void setCurrentDir(Path currentDir) {
        this.currentDir = currentDir;
    }

    public Path getRenameFrom() {
        return renameFrom;
    }

    public void setRenameFrom(Path renameFrom) {
        this.renameFrom = renameFrom;
    }

    public FileSystemService getFsService() {
        return fsService;
    }

    public LogService getLogService() {
        return logService;
    }

    public TransferType getTransferType() {
        return transferType;
    }

    public void setTransferType(TransferType transferType) {
        this.transferType = transferType;
    }

    private String toPermissionKey(java.nio.file.Path path) {
        if (path == null) {
            return null;
        }

        java.nio.file.Path root = fsService.getRoot().toAbsolutePath().normalize();
        java.nio.file.Path abs = path.toAbsolutePath().normalize();

        java.nio.file.Path rel;
        if (abs.startsWith(root)) {
            rel = root.relativize(abs);
        } else {

            rel = abs;
        }

        String key = "/" + rel.toString().replace('\\', '/');

        if (key.length() > 1 && key.endsWith("/")) {
            key = key.substring(0, key.length() - 1);
        }

        return key;
    }

    public boolean isOwnerOfPath(java.nio.file.Path path) {
        if (path == null) {
            return false;
        }
        User u = this.user;
        if (u == null || u.getHomeDirectory() == null) {
            return false;
        }
        java.nio.file.Path home = u.getHomeDirectory().toAbsolutePath().normalize();
        java.nio.file.Path target = path.toAbsolutePath().normalize();
        return target.startsWith(home);
    }

    private long perUserDownloadWindowStart = System.currentTimeMillis();
    private long perUserDownloadBytes = 0L;

    private long perUserUploadWindowStart = System.currentTimeMillis();
    private long perUserUploadBytes = 0L;

    private int resolveDownloadLimitKbps() {
        User u = this.user;
        if (u == null) {
            return 0;
        }
        int userLimit = u.getDownloadLimitKbps();
        int globalLimit = 0;
        if (server != null) {
            globalLimit = server.getGlobalDownloadLimitKbps();
        }

        if (userLimit == -1) {

            return globalLimit;
        }
        if (userLimit > 0) {
            return userLimit;
        }

        return 0;
    }

    private int resolveUploadLimitKbps() {
        User u = this.user;
        if (u == null) {
            return 0;
        }
        int userLimit = u.getUploadLimitKbps();
        int globalLimit = 0;
        if (server != null) {
            globalLimit = server.getGlobalUploadLimitKbps();
        }

        if (userLimit == -1) {

            return globalLimit;
        }
        if (userLimit > 0) {
            return userLimit;
        }
        return 0;
    }

    public void throttleDownloadBytes(int bytes) {
        if (bytes <= 0) {
            return;
        }
        int limitKbps = resolveDownloadLimitKbps();
        if (limitKbps <= 0) {

            return;
        }
        long now = System.currentTimeMillis();
        long limitBytesPerSec = (long) limitKbps * 1024L;

        long elapsed = now - perUserDownloadWindowStart;
        if (elapsed >= 1000L) {

            perUserDownloadWindowStart = now;
            perUserDownloadBytes = 0L;
            elapsed = 0L;
        }

        perUserDownloadBytes += bytes;
        if (perUserDownloadBytes > limitBytesPerSec) {
            long remaining = 1000L - elapsed;
            if (remaining > 0L) {
                try {
                    Thread.sleep(remaining);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            perUserDownloadWindowStart = System.currentTimeMillis();
            perUserDownloadBytes = 0L;
        }
    }

    public void throttleUploadBytes(int bytes) {
        if (bytes <= 0) {
            return;
        }
        int limitKbps = resolveUploadLimitKbps();
        if (limitKbps <= 0) {

            return;
        }
        long now = System.currentTimeMillis();
        long limitBytesPerSec = (long) limitKbps * 1024L;

        long elapsed = now - perUserUploadWindowStart;
        if (elapsed >= 1000L) {

            perUserUploadWindowStart = now;
            perUserUploadBytes = 0L;
            elapsed = 0L;
        }

        perUserUploadBytes += bytes;
        if (perUserUploadBytes > limitBytesPerSec) {
            long remaining = 1000L - elapsed;
            if (remaining > 0L) {
                try {
                    Thread.sleep(remaining);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            perUserUploadWindowStart = System.currentTimeMillis();
            perUserUploadBytes = 0L;
        }
    }

    public boolean canViewFile(java.nio.file.Path file) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }

        String key = toPermissionKey(file);
        if (key == null) {
            return false;
        }

        Boolean allowed = permissionService.checkFileView(user.getUsername(), key);
        System.out.println(user.getUsername());
        System.out.println(key);
        System.out.println(allowed);
        if (allowed != null) {
            return allowed;
        }

        return true;
    }

    public boolean canDownloadFile(java.nio.file.Path file) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }

        if (!canViewFile(file)) {
            return false;
        }

        String key = toPermissionKey(file);
        if (key == null) {
            return false;
        }

        Boolean allowed = permissionService.checkFileDownload(user.getUsername(), key);
        if (allowed != null) {
            return allowed;
        }

        return true;
    }

    public boolean canEditFile(java.nio.file.Path file) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }

        if (!canViewFile(file)) {
            return false;
        }

        String key = toPermissionKey(file);
        if (key == null) {
            return false;
        }

        Boolean allowed = permissionService.checkFileEdit(user.getUsername(), key);
        if (allowed != null) {
            return allowed;
        }

        return isOwnerOfPath(file);
    }

    public boolean canDeleteFile(java.nio.file.Path file) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }

        return canEditFile(file);
    }

    public boolean canListFolder(java.nio.file.Path dir) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }

        if (!canViewFile(dir)) {
            return false;
        }

        String key = toPermissionKey(dir);
        if (key == null) {
            return false;
        }

        Boolean allowed = permissionService.checkFolderList(user.getUsername(), key);
        if (allowed != null) {
            return allowed;
        }

        return true;
    }

    public boolean canCreateInFolder(java.nio.file.Path dir) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }

        if (!canViewFile(dir)) {
            return false;
        }

        String key = toPermissionKey(dir);
        if (key == null) {
            return false;
        }

        Boolean allowed = permissionService.checkFolderCreate(user.getUsername(), key);
        if (allowed != null) {
            return allowed;
        }

        return isOwnerOfPath(dir);
    }

    public boolean canDeleteFolder(java.nio.file.Path dir) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }

        if (!canViewFile(dir)) {
            return false;
        }

        String key = toPermissionKey(dir);
        if (key == null) {
            return false;
        }

        Boolean allowed = permissionService.checkFolderDelete(user.getUsername(), key);
        if (allowed != null) {
            return allowed;
        }

        return isOwnerOfPath(dir);
    }

    public void close() {
        try {
            closePassiveServerSocket();
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public synchronized int enterPassiveMode() throws IOException {
        closePassiveServerSocket();
        passiveServerSocket = new ServerSocket(0);

        activeDataHost = null;
        activeDataPort = -1;
        activeDataAf = null;
        return passiveServerSocket.getLocalPort();
    }

    public synchronized Socket acceptPassiveDataConnection() throws IOException {
        if (passiveServerSocket == null) {
            throw new IOException("Passive mode not initialised");
        }
        try {
            Socket data = passiveServerSocket.accept();
            data.setSoTimeout(10_000);
            return data;
        } finally {
            closePassiveServerSocket();
        }
    }

    public synchronized void closePassiveServerSocket() {
        if (passiveServerSocket != null && !passiveServerSocket.isClosed()) {
            try {
                passiveServerSocket.close();
            } catch (IOException ignored) {
            }
        }
        passiveServerSocket = null;
    }

    public synchronized void setActiveDataEndpoint(String host, int port, String af) {
        this.activeDataHost = host;
        this.activeDataPort = port;
        this.activeDataAf = af;

        closePassiveServerSocket();
    }

    public String getActiveDataHost() {
        return activeDataHost;
    }

    public int getActiveDataPort() {
        return activeDataPort;
    }

    public String getActiveDataAf() {
        return activeDataAf;
    }

    public synchronized Socket openActiveDataConnection() throws IOException {
        if (activeDataHost == null || activeDataPort <= 0) {
            throw new IOException("Active data endpoint not set");
        }
        Socket s = new Socket();
        s.connect(new InetSocketAddress(activeDataHost, activeDataPort), 10_000);
        s.setSoTimeout(10_000);
        return s;
    }

    public Socket openDataConnection() throws IOException {
        if (passiveServerSocket != null) {
            return acceptPassiveDataConnection();
        }
        if (activeDataHost != null && activeDataPort > 0) {
            return openActiveDataConnection();
        }
        return null;
    }

    private static class SocketWrapper {

        private final Socket socket;
        private final BufferedReader reader;
        private final BufferedWriter writer;

        SocketWrapper(Socket socket) throws IOException {
            this.socket = socket;
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            this.writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        }

        public BufferedReader getReader() {
            return reader;
        }

        public BufferedWriter getWriter() {
            return writer;
        }

        public void close() throws IOException {
            socket.close();
        }
    }
}
