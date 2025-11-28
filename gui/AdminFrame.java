package ua.kpi.ftpserver.gui;

import ua.kpi.ftpserver.core.FtpServer;
import ua.kpi.ftpserver.service.FileSystemService;
import ua.kpi.ftpserver.service.LogService;
import ua.kpi.ftpserver.service.PermissionService;
import ua.kpi.ftpserver.service.SettingsService;
import ua.kpi.ftpserver.service.UserService;

import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JFrame {

    private final FileSystemService fsService;
    private final UserService userService;
    private final LogService logService;
    private final FtpServer ftpServer;
    private final SettingsService settingsService;
    private final PermissionService permissionService;

    private final JLabel statusLabel = new JLabel();

    private FileSystemTab fileSystemTab;
    private UsersTab usersTab;
    private LoginEventsTab loginEventsTab;
    private LogTab logTab;
    private SettingsTab settingsTab;

    public AdminFrame(FileSystemService fsService, UserService userService, LogService logService, FtpServer ftpServer, SettingsService settingsService, PermissionService permissionService) {
        super("FTP Server Admin");
        this.fsService = fsService;
        this.userService = userService;
        this.logService = logService;
        this.ftpServer = ftpServer;
        this.settingsService = settingsService;
        this.permissionService = permissionService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initUi();
        updateStatusLabel();
        startLogRefresher();
    }

    private void initUi() {

        fileSystemTab = new FileSystemTab(fsService, userService, permissionService);
        usersTab = new UsersTab(userService, fsService, () -> fileSystemTab.refreshUserList());
        loginEventsTab = new LoginEventsTab(userService);
        logTab = new LogTab(logService);
        settingsTab = new SettingsTab(fsService, settingsService, permissionService, ftpServer, logService, () -> fileSystemTab.refreshTree(), this::updateStatusLabel);

        JTabbedPane tabs = new JTabbedPane();
        addTab(tabs, fileSystemTab);
        addTab(tabs, usersTab);
        addTab(tabs, loginEventsTab);
        addTab(tabs, logTab);
        addTab(tabs, settingsTab);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(tabs, BorderLayout.CENTER);
        getContentPane().add(statusLabel, BorderLayout.SOUTH);
    }

    private void addTab(JTabbedPane tabs, AdminTab tab) {
        tabs.addTab(tab.getTitle(), tab.getComponent());
    }

    private void startLogRefresher() {
        javax.swing.Timer timer = new javax.swing.Timer(2000, e -> logTab.refreshLogs());
        timer.setRepeats(true);
        timer.start();
    }

    private void updateStatusLabel() {
        String running = ftpServer.isRunning() ? "RUNNING" : "STOPPED";
        statusLabel.setText("Стан сервера: " + running + " | Порт: " + ftpServer.getPort() + " | Root: " + fsService.getRoot());
    }
}
