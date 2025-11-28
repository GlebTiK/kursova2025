package ua.kpi.ftpserver.gui;

import ua.kpi.ftpserver.model.LoginEvent;
import ua.kpi.ftpserver.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LoginEventsTab extends JPanel implements AdminTab {

    private final UserService userService;
    private final JTable loginEventsTable = new JTable();

    public LoginEventsTab(UserService userService) {
        this.userService = userService;
        initUi();
        refreshLoginEvents();
    }

    private void initUi() {
        setLayout(new BorderLayout());

        JScrollPane scroll = new JScrollPane(loginEventsTable);
        add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refreshBtn = new JButton("Оновити");
        refreshBtn.addActionListener(e -> refreshLoginEvents());
        buttons.add(refreshBtn);

        add(buttons, BorderLayout.SOUTH);
    }

    public void refreshLoginEvents() {
        List<LoginEvent> events = userService.getLoginEvents();
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Користувач", "Час входу"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (LoginEvent ev : events) {
            model.addRow(new Object[]{ev.getUsername(), ev.getLoginTime()});
        }
        loginEventsTable.setModel(model);
    }

    @Override
    public String getTitle() {
        return "Історія входів";
    }

    @Override
    public JComponent getComponent() {
        return this;
    }
}
