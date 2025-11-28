package ua.kpi.ftpserver.gui;

import ua.kpi.ftpserver.core.FtpServer;
import ua.kpi.ftpserver.service.FileSystemService;
import ua.kpi.ftpserver.service.LogService;
import ua.kpi.ftpserver.service.PermissionService;
import ua.kpi.ftpserver.service.SettingsService;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SettingsTab extends JPanel implements AdminTab {

    private final FileSystemService fsService;
    private final SettingsService settingsService;
    private final PermissionService permissionService;
    private final FtpServer ftpServer;
    private final LogService logService;
    private final Runnable refreshFsTreeCallback;
    private final Runnable statusUpdateCallback;

    public SettingsTab(FileSystemService fsService, SettingsService settingsService, PermissionService permissionService, FtpServer ftpServer, LogService logService, Runnable refreshFsTreeCallback, Runnable statusUpdateCallback) {
        this.fsService = fsService;
        this.settingsService = settingsService;
        this.permissionService = permissionService;
        this.ftpServer = ftpServer;
        this.logService = logService;
        this.refreshFsTreeCallback = refreshFsTreeCallback;
        this.statusUpdateCallback = statusUpdateCallback;
        initUi();
    }

    private void initUi() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        Path currentRoot = fsService.getRoot();
        JTextField rootField = new JTextField(currentRoot.toString());

        JTextField dbField = new JTextField(settingsService.getDatabasePath());
        JCheckBox anonymousBox = new JCheckBox("Дозволити анонімний вхід", settingsService.isAnonymousAllowed());

        int currentPort = settingsService.getFtpPort(ftpServer.getPort());
        JTextField portField = new JTextField(Integer.toString(currentPort));

        int currentMaxConn = ftpServer.getMaxConnections();
        if (currentMaxConn <= 0) {
            currentMaxConn = settingsService.getMaxConnections(1);
        }
        JTextField maxConnField = new JTextField(Integer.toString(currentMaxConn));

        int currentGlobalDownload = ftpServer.getGlobalDownloadLimitKbps();
        if (currentGlobalDownload <= 0) {
            currentGlobalDownload = settingsService.getGlobalDownloadLimitKbps(0);
        }
        JTextField globalDownloadField = new JTextField(Integer.toString(currentGlobalDownload));

        int currentGlobalUpload = ftpServer.getGlobalUploadLimitKbps();
        if (currentGlobalUpload <= 0) {
            currentGlobalUpload = settingsService.getGlobalUploadLimitKbps(0);
        }
        JTextField globalUploadField = new JTextField(Integer.toString(currentGlobalUpload));

        form.add(new JLabel("Коренева папка FTP:"));
        form.add(rootField);
        form.add(new JLabel("Файл SQLite бази:"));
        form.add(dbField);
        form.add(new JLabel("Порт FTP-сервера:"));
        form.add(portField);
        form.add(new JLabel("Максимум одночасних з'єднань:"));
        form.add(maxConnField);
        form.add(new JLabel("Анонімний вхід:"));
        form.add(anonymousBox);
        form.add(new JLabel("Глобальний ліміт завантаження (кБ/с, 0 = без обмеження):"));
        form.add(globalDownloadField);
        form.add(new JLabel("Глобальний ліміт відвантаження (кБ/с, 0 = без обмеження):"));
        form.add(globalUploadField);

        DefaultPermissionsPanel defaultPermsPanel = new DefaultPermissionsPanel(permissionService);

        JPanel buttons = new JPanel();
        JButton saveBtn = new JButton("Зберегти налаштування");
        JButton startBtn = new JButton("Запустити сервер");
        JButton stopBtn = new JButton("Зупинити сервер");

        saveBtn.addActionListener(e -> {
            try {

                Path newRoot = Paths.get(rootField.getText().trim());
                fsService.setRoot(newRoot);
                fsService.initRoot();
                settingsService.setRootPath(newRoot);
                if (refreshFsTreeCallback != null) {
                    refreshFsTreeCallback.run();
                }

                settingsService.setAnonymousAllowed(anonymousBox.isSelected());

                String newDbPath = dbField.getText().trim();
                if (!newDbPath.isEmpty() && !newDbPath.equals(settingsService.getDatabasePath())) {
                    settingsService.changeDatabasePath(newDbPath);
                }

                String portText = portField.getText().trim();
                int newPort = Integer.parseInt(portText);
                if (newPort <= 0 || newPort > 65535) {
                    throw new IllegalArgumentException("Некоректний порт: " + newPort);
                }
                settingsService.setFtpPort(newPort);
                ftpServer.setPort(newPort);

                String maxConnText = maxConnField.getText().trim();
                int newMaxConn = Integer.parseInt(maxConnText);
                settingsService.setMaxConnections(newMaxConn);
                ftpServer.setMaxConnections(newMaxConn);

                String globalDlText = globalDownloadField.getText().trim();
                String globalUlText = globalUploadField.getText().trim();
                int newGlobalDl = globalDlText.isEmpty() ? 0 : Integer.parseInt(globalDlText);
                int newGlobalUl = globalUlText.isEmpty() ? 0 : Integer.parseInt(globalUlText);
                if (newGlobalDl < 0) newGlobalDl = 0;
                if (newGlobalUl < 0) newGlobalUl = 0;
                settingsService.setGlobalDownloadLimitKbps(newGlobalDl);
                settingsService.setGlobalUploadLimitKbps(newGlobalUl);
                ftpServer.setGlobalDownloadLimitKbps(newGlobalDl);
                ftpServer.setGlobalUploadLimitKbps(newGlobalUl);

                defaultPermsPanel.applyChanges();

                JOptionPane.showMessageDialog(this, "Налаштування збережено.", "OK", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                logService.log("Failed to save settings: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "Помилка збереження налаштувань:\n" + ex.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
            }
        });

        startBtn.addActionListener(e -> {
            ftpServer.start();
            if (statusUpdateCallback != null) {
                statusUpdateCallback.run();
            }
        });

        stopBtn.addActionListener(e -> {
            ftpServer.stop();
            if (statusUpdateCallback != null) {
                statusUpdateCallback.run();
            }
        });

        buttons.add(saveBtn);
        buttons.add(startBtn);
        buttons.add(stopBtn);

        add(form, BorderLayout.NORTH);
        add(defaultPermsPanel, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public String getTitle() {
        return "Налаштування";
    }

    @Override
    public JComponent getComponent() {
        return this;
    }
}
