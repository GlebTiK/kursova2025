package ua.kpi.ftpserver.gui;

import ua.kpi.ftpserver.model.User;
import ua.kpi.ftpserver.service.FileSystemService;
import ua.kpi.ftpserver.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class UsersTab extends JPanel implements AdminTab {

    private final UserService userService;
    private final FileSystemService fsService;
    private final Runnable usersChangedCallback;

    private final JTable userTable = new JTable();

    public UsersTab(UserService userService, FileSystemService fsService, Runnable usersChangedCallback) {
        this.userService = userService;
        this.fsService = fsService;
        this.usersChangedCallback = usersChangedCallback;
        initUi();
        refreshUsers();
    }

    private void initUi() {
        setLayout(new BorderLayout());

        JScrollPane scroll = new JScrollPane(userTable);
        add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton addBtn = new JButton("Додати");
        JButton editBtn = new JButton("Редагувати");
        JButton deleteBtn = new JButton("Видалити");

        addBtn.addActionListener(e -> onAddUser());
        editBtn.addActionListener(e -> onEditUser());
        deleteBtn.addActionListener(e -> onDeleteUser());

        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);
        add(buttons, BorderLayout.SOUTH);

        JPopupMenu popup = new JPopupMenu();
        JMenuItem settingsItem = new JMenuItem("Налаштування користувача...");
        settingsItem.addActionListener(e -> onEditUser());
        popup.add(settingsItem);

        userTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                maybeShowPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                maybeShowPopup(e);
            }

            private void maybeShowPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = userTable.rowAtPoint(e.getPoint());
                    if (row >= 0 && row < userTable.getRowCount()) {
                        userTable.setRowSelectionInterval(row, row);
                    }
                    popup.show(userTable, e.getX(), e.getY());
                }
            }
        });
    }

    public void refreshUsers() {
        List<User> users = userService.listUsers();
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Логін", "Адмін", "Домашній каталог"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (User u : users) {
            model.addRow(new Object[]{u.getUsername(), u.isAdmin(), u.getHomeDirectory().toString()});
        }
        userTable.setModel(model);

        if (usersChangedCallback != null) {
            usersChangedCallback.run();
        }
    }

    private void onAddUser() {
        JTextField loginField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JCheckBox adminBox = new JCheckBox("Адмін");
        JTextField homeField = new JTextField(fsService.getRoot().resolve("home").toString());
        JTextField downloadLimitField = new JTextField("0");
        JTextField uploadLimitField = new JTextField("0");

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Логін:"));
        panel.add(loginField);
        panel.add(new JLabel("Пароль:"));
        panel.add(passField);
        panel.add(new JLabel("Домашній каталог:"));
        panel.add(homeField);
        panel.add(new JLabel("Швидкість завантаження (кБ/с, 0 = без обмеження, -1 = глобальний ліміт):"));
        panel.add(downloadLimitField);
        panel.add(new JLabel("Швидкість відвантаження (кБ/с, 0 = без обмеження, -1 = глобальний ліміт):"));
        panel.add(uploadLimitField);
        panel.add(adminBox);

        int res = JOptionPane.showConfirmDialog(this, panel, "Новий користувач", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String login = loginField.getText().trim();
            String pass = new String(passField.getPassword());
            boolean admin = adminBox.isSelected();
            Path home = Paths.get(homeField.getText().trim());

            int downloadLimit;
            int uploadLimit;
            try {
                String dlText = downloadLimitField.getText().trim();
                String ulText = uploadLimitField.getText().trim();
                downloadLimit = dlText.isEmpty() ? 0 : Integer.parseInt(dlText);
                uploadLimit = ulText.isEmpty() ? 0 : Integer.parseInt(ulText);
                if (downloadLimit < -1 || uploadLimit < -1) {
                    JOptionPane.showMessageDialog(this, "Швидкість не може бути меншою за -1.", "Помилка введення", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Невірний формат швидкості. Використовуйте цілі числа.", "Помилка введення", JOptionPane.ERROR_MESSAGE);
                return;
            }

            userService.addOrUpdateUser(login, pass, admin, home, downloadLimit, uploadLimit);
            refreshUsers();
        }
    }

    private void onEditUser() {
        int row = userTable.getSelectedRow();
        if (row < 0) return;
        String username = (String) userTable.getValueAt(row, 0);
        List<User> users = userService.listUsers();
        User selected = users.stream().filter(u -> u.getUsername().equals(username)).findFirst().orElse(null);
        if (selected == null) return;

        JTextField loginField = new JTextField(selected.getUsername());
        JPasswordField passField = new JPasswordField(selected.getPassword());
        JCheckBox adminBox = new JCheckBox("Адмін", selected.isAdmin());
        JTextField homeField = new JTextField(selected.getHomeDirectory().toString());
        JTextField downloadLimitField = new JTextField(Integer.toString(selected.getDownloadLimitKbps()));
        JTextField uploadLimitField = new JTextField(Integer.toString(selected.getUploadLimitKbps()));

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Логін:"));
        panel.add(loginField);
        panel.add(new JLabel("Пароль:"));
        panel.add(passField);
        panel.add(new JLabel("Домашній каталог:"));
        panel.add(homeField);
        panel.add(new JLabel("Швидкість завантаження (кБ/с, 0 = без обмеження, -1 = глобальний ліміт):"));
        panel.add(downloadLimitField);
        panel.add(new JLabel("Швидкість відвантаження (кБ/с, 0 = без обмеження, -1 = глобальний ліміт):"));
        panel.add(uploadLimitField);
        panel.add(adminBox);

        int res = JOptionPane.showConfirmDialog(this, panel, "Редагування користувача", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String login = loginField.getText().trim();
            String pass = new String(passField.getPassword());
            boolean admin = adminBox.isSelected();
            Path home = Paths.get(homeField.getText().trim());

            int downloadLimit;
            int uploadLimit;
            try {
                String dlText = downloadLimitField.getText().trim();
                String ulText = uploadLimitField.getText().trim();
                downloadLimit = dlText.isEmpty() ? 0 : Integer.parseInt(dlText);
                uploadLimit = ulText.isEmpty() ? 0 : Integer.parseInt(ulText);
                if (downloadLimit < -1 || uploadLimit < -1) {
                    JOptionPane.showMessageDialog(this, "Швидкість не може бути меншою за -1.", "Помилка введення", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Невірний формат швидкості. Використовуйте цілі числа.", "Помилка введення", JOptionPane.ERROR_MESSAGE);
                return;
            }

            userService.addOrUpdateUser(login, pass, admin, home, downloadLimit, uploadLimit);
            refreshUsers();
        }
    }

    private void onDeleteUser() {
        int row = userTable.getSelectedRow();
        if (row < 0) return;
        String username = (String) userTable.getValueAt(row, 0);
        int res = JOptionPane.showConfirmDialog(this, "Видалити користувача " + username + "?", "Підтвердження", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            userService.deleteUser(username);
            refreshUsers();
        }
    }

    @Override
    public String getTitle() {
        return "Користувачі";
    }

    @Override
    public JComponent getComponent() {
        return this;
    }
}
