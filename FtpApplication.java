package ua.kpi.ftpserver;

import ua.kpi.ftpserver.core.FtpServer;
import ua.kpi.ftpserver.gui.AdminFrame;
import ua.kpi.ftpserver.persistence.Database;
import ua.kpi.ftpserver.service.FileSystemService;
import ua.kpi.ftpserver.service.LogService;
import ua.kpi.ftpserver.service.SettingsService;
import ua.kpi.ftpserver.service.UserService;
import ua.kpi.ftpserver.service.PermissionService;

import javax.swing.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FtpApplication {

    public static void main(String[] args) {
        LogService logService = LogService.getInstance();

        Path defaultRoot = Paths.get("ftp-root");
        FileSystemService fsService = new FileSystemService(defaultRoot);
        fsService.initRoot();

        Database db = new Database("ftp.db");
        SettingsService settingsService = new SettingsService(db, logService);

        Path rootFromSettings = settingsService.getRootPath(defaultRoot);
        fsService.setRoot(rootFromSettings);
        fsService.initRoot();

        int defaultPort = 2121;
        int port = settingsService.getFtpPort(defaultPort);

        UserService userService = new UserService(db, fsService, logService, settingsService);
        userService.initDefaultAdmin();

        PermissionService permissionService = new PermissionService(db);

        int defaultMaxConnections = 1;
        int maxConnections = settingsService.getMaxConnections(defaultMaxConnections);

        int globalDownloadLimitKbps = settingsService.getGlobalDownloadLimitKbps(0);
        int globalUploadLimitKbps = settingsService.getGlobalUploadLimitKbps(0);

        FtpServer ftpServer = new FtpServer(port, maxConnections, fsService, userService, logService, permissionService);
        ftpServer.setGlobalDownloadLimitKbps(globalDownloadLimitKbps);
        ftpServer.setGlobalUploadLimitKbps(globalUploadLimitKbps);

        ftpServer.start();

        SwingUtilities.invokeLater(() -> {
            AdminFrame frame = new AdminFrame(fsService, userService, logService, ftpServer, settingsService, permissionService);
            frame.setVisible(true);
        });
    }
}
