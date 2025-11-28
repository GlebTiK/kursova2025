package ua.kpi.ftpserver.core;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.core.session.SessionHandler;
import ua.kpi.ftpserver.service.FileSystemService;
import ua.kpi.ftpserver.service.LogService;
import ua.kpi.ftpserver.service.PermissionService;
import ua.kpi.ftpserver.service.UserService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.atomic.AtomicInteger;

public class FtpServer {

    private final FileSystemService fsService;
    private final UserService userService;
    private final LogService logService;
    private final PermissionService permissionService;

    private volatile boolean running;
    private ServerSocket serverSocket;
    private Thread thread;
    private int port;
    private volatile int maxConnections;
    private volatile int globalDownloadLimitKbps;
    private volatile int globalUploadLimitKbps;
    private final AtomicInteger activeConnections = new AtomicInteger(0);

    public FtpServer(int port, int maxConnections, FileSystemService fsService, UserService userService, LogService logService, PermissionService permissionService) {
        this.port = port;
        this.maxConnections = maxConnections > 0 ? maxConnections : 1;
        this.globalDownloadLimitKbps = 0;
        this.globalUploadLimitKbps = 0;
        this.fsService = fsService;
        this.userService = userService;
        this.logService = logService;
        this.permissionService = permissionService;
    }

    public synchronized void setPort(int port) {
        this.port = port;
        logService.log("FTP server port set to " + port + " (will be used on next start)");
    }

    public synchronized int getPort() {
        return port;
    }

    public synchronized int getMaxConnections() {
        return maxConnections;
    }

    public synchronized void setMaxConnections(int maxConnections) {
        if (maxConnections <= 0) {
            maxConnections = 1;
        }
        this.maxConnections = maxConnections;
        logService.log("FTP max connections set to " + maxConnections);
    }

    public synchronized int getGlobalDownloadLimitKbps() {
        return globalDownloadLimitKbps;
    }

    public synchronized void setGlobalDownloadLimitKbps(int limitKbps) {
        if (limitKbps < 0) {
            limitKbps = 0;
        }
        this.globalDownloadLimitKbps = limitKbps;
        logService.log("FTP global download limit set to " + limitKbps + " KB/s");
    }

    public synchronized int getGlobalUploadLimitKbps() {
        return globalUploadLimitKbps;
    }

    public synchronized void setGlobalUploadLimitKbps(int limitKbps) {
        if (limitKbps < 0) {
            limitKbps = 0;
        }
        this.globalUploadLimitKbps = limitKbps;
        logService.log("FTP global upload limit set to " + limitKbps + " KB/s");
    }

    public synchronized void start() {
        if (running) {
            logService.log("FTP server already running.");
            return;
        }
        running = true;
        thread = new Thread(this::runLoop, "ftp-server-main");
        thread.setDaemon(true);
        thread.start();
    }

    private void runLoop() {
        logService.log("Starting FTP server on port " + port);
        try (ServerSocket ss = new ServerSocket(port)) {
            synchronized (this) {
                serverSocket = ss;
            }
            while (running) {
                try {
                    Socket client = ss.accept();
                    if (!running) {
                        client.close();
                        break;
                    }
                    handleNewClient(client);
                } catch (SocketException se) {
                    if (running) {
                        logService.log("Socket exception in server loop: " + se.getMessage());
                    }
                    break;
                }
            }
        } catch (IOException e) {
            logService.log("Server stopped with error: " + e.getMessage());
        } finally {
            synchronized (this) {
                serverSocket = null;
            }
            running = false;
            logService.log("FTP server loop finished.");
        }
    }

    private void handleNewClient(Socket client) {
        logService.log("Accepted client from " + client.getRemoteSocketAddress());
        int current = activeConnections.get();
        if (current >= maxConnections) {
            logService.log("Too many active connections (" + current + "/" + maxConnections + ") - rejecting " + client.getRemoteSocketAddress());
            try {
                client.close();
            } catch (IOException ignored) {
            }
            return;
        }
        try {
            Session session = new Session(client, fsService, logService, permissionService, this);
            SessionHandler handler = new SessionHandler(session, userService, activeConnections);
            activeConnections.incrementAndGet();
            Thread t = new Thread(handler, "ftp-client-" + client.getPort());
            t.start();
        } catch (IOException e) {
            logService.log("Failed to create session: " + e.getMessage());
            try {
                client.close();
            } catch (IOException ignored) {
            }
        }
    }

    public synchronized void stop() {
        if (!running) {
            logService.log("FTP server already stopped.");
            return;
        }
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
        logService.log("Stop requested for FTP server.");
    }

    public boolean isRunning() {
        return running;
    }
}
