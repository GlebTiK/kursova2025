package ua.kpi.ftpserver.gui;

import ua.kpi.ftpserver.service.LogService;

import javax.swing.*;
import java.awt.*;

public class LogTab extends JPanel implements AdminTab {

    private final LogService logService;
    private final JTextArea logArea = new JTextArea();

    public LogTab(LogService logService) {
        this.logService = logService;
        initUi();
        refreshLogs();
    }

    private void initUi() {
        setLayout(new BorderLayout());
        logArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(logArea);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshLogs() {
        StringBuilder sb = new StringBuilder();
        for (String l : logService.getEntriesSnapshot()) {
            sb.append(l).append("\n");
        }
        logArea.setText(sb.toString());
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    @Override
    public String getTitle() {
        return "Логи";
    }

    @Override
    public JComponent getComponent() {
        return this;
    }
}
