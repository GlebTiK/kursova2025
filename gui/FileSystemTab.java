package ua.kpi.ftpserver.gui;

import ua.kpi.ftpserver.model.DefaultPermissions;
import ua.kpi.ftpserver.model.PermissionEntry;
import ua.kpi.ftpserver.model.User;
import ua.kpi.ftpserver.service.FileSystemService;
import ua.kpi.ftpserver.service.PermissionService;
import ua.kpi.ftpserver.service.UserService;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileSystemTab extends JPanel implements AdminTab {

    private final FileSystemService fsService;
    private final UserService userService;
    private final PermissionService permissionService;

    private final JTree fsTree = new JTree();
    private final JComboBox<String> permUserCombo = new JComboBox<>();
    private final JCheckBox permViewBox = new JCheckBox("Переглядати файли (v)");
    private final JCheckBox permDownloadBox = new JCheckBox("Завантажити / показати список файлів у папці (r)");
    private final JCheckBox permEditBox = new JCheckBox("Редагувати / створити файл у папці / видалити (w)");
    private final JButton permSaveBtn = new JButton("Зберегти права");
    private final JLabel permPathLabel = new JLabel("Об'єкт: (не вибрано)");

    public FileSystemTab(FileSystemService fsService, UserService userService, PermissionService permissionService) {
        this.fsService = fsService;
        this.userService = userService;
        this.permissionService = permissionService;
        initUi();
        refreshTree();
        refreshUserList();
    }

    private void initUi() {
        setLayout(new BorderLayout());

        JScrollPane scroll = new JScrollPane(fsTree);
        add(scroll, BorderLayout.CENTER);

        JPanel permPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        permPanel.add(new JLabel("Шлях:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        permPanel.add(permPathLabel, gbc);

        row++;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;

        gbc.gridx = 0;
        gbc.gridy = row;
        permPanel.add(new JLabel("Користувач:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        permPanel.add(permUserCombo, gbc);

        row++;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;

        gbc.gridx = 0;
        gbc.gridy = row;
        permPanel.add(permViewBox, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        permPanel.add(permDownloadBox, gbc);

        gbc.gridx = 2;
        gbc.gridy = row;
        permPanel.add(permEditBox, gbc);

        gbc.gridx = 3;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        permPanel.add(permSaveBtn, gbc);

        add(permPanel, BorderLayout.SOUTH);

        fsTree.addTreeSelectionListener(e -> onFsSelectionChanged());
        permUserCombo.addActionListener(e -> onPermUserChanged());
        permSaveBtn.addActionListener(e -> onSavePermissions());

        setPermissionControlsEnabled(false);
    }

    public void refreshTree() {
        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(new FsNode(fsService.getRoot()));
        buildFsTree(rootNode, fsService.getRoot(), 2);
        fsTree.setModel(new DefaultTreeModel(rootNode));
    }

    public void refreshUserList() {
        Object selected = permUserCombo.getSelectedItem();
        permUserCombo.removeAllItems();
        for (User u : userService.listUsers()) {
            permUserCombo.addItem(u.getUsername());
        }
        if (selected != null) {
            permUserCombo.setSelectedItem(selected);
        }
        if (permUserCombo.getItemCount() > 0 && permUserCombo.getSelectedIndex() < 0) {
            permUserCombo.setSelectedIndex(0);
        }
    }

    private void buildFsTree(DefaultMutableTreeNode parent, Path path, int depth) {
        if (depth <= 0) return;
        try {
            Files.list(path).forEach(p -> {
                DefaultMutableTreeNode child = new DefaultMutableTreeNode(new FsNode(p));
                parent.add(child);
                if (Files.isDirectory(p)) {
                    buildFsTree(child, p, depth - 1);
                }
            });
        } catch (Exception ignored) {
        }
    }

    private void onFsSelectionChanged() {
        Path path = getSelectedFsPath();
        if (path == null) {
            permPathLabel.setText("Об'єкт: (не вибрано)");
            setPermissionControlsEnabled(false);
            return;
        }
        permPathLabel.setText("Об'єкт: " + fsService.toUnixRelative(path));
        setPermissionControlsEnabled(true);
        loadPermissionsForSelection();
    }

    private void onPermUserChanged() {
        if (permUserCombo.getSelectedItem() == null) {
            return;
        }
        loadPermissionsForSelection();
    }

    private void onSavePermissions() {
        Path path = getSelectedFsPath();
        Object userObj = permUserCombo.getSelectedItem();
        if (path == null || userObj == null) {
            JOptionPane.showMessageDialog(this, "Спочатку оберіть файл/папку та користувача.", "Немає вибору", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String username = userObj.toString();
        String pathStr = fsService.toUnixRelative(path);

        permissionService.savePermission(new PermissionEntry(username, pathStr, PermissionService.PERM_VIEW, permViewBox.isSelected()));
        permissionService.savePermission(new PermissionEntry(username, pathStr, PermissionService.PERM_DOWNLOAD, permDownloadBox.isSelected()));
        permissionService.savePermission(new PermissionEntry(username, pathStr, PermissionService.PERM_EDIT, permEditBox.isSelected()));

        JOptionPane.showMessageDialog(this, "Права доступу збережено.", "OK", JOptionPane.INFORMATION_MESSAGE);
    }

    private Path getSelectedFsPath() {
        Object sel = fsTree.getLastSelectedPathComponent();
        if (!(sel instanceof DefaultMutableTreeNode)) {
            return null;
        }
        DefaultMutableTreeNode node = (DefaultMutableTreeNode) sel;
        Object uo = node.getUserObject();
        if (uo instanceof FsNode) {
            return ((FsNode) uo).getPath();
        }
        return null;
    }

    private void loadPermissionsForSelection() {
        Path path = getSelectedFsPath();
        Object userObj = permUserCombo.getSelectedItem();
        if (path == null || userObj == null) {
            setPermissionControlsEnabled(false);
            return;
        }
        setPermissionControlsEnabled(true);

        String username = userObj.toString();
        String pathStr = fsService.toUnixRelative(path);

        boolean owner = false;
        User user = userService.findByUsername(username);
        if (user != null && user.getHomeDirectory() != null) {
            try {
                Path home = user.getHomeDirectory().toAbsolutePath().normalize();
                Path target = path.toAbsolutePath().normalize();
                owner = target.startsWith(home);
            } catch (Exception ignored) {
            }
        }

        DefaultPermissions defaults = permissionService.loadDefaultPermissions();
        boolean defView = owner ? defaults.isOwnerView() : defaults.isOthersView();
        boolean defDownload = owner ? defaults.isOwnerDownload() : defaults.isOthersDownload();
        boolean defEdit = owner ? defaults.isOwnerEdit() : defaults.isOthersEdit();

        PermissionEntry eView = permissionService.getPermission(username, pathStr, PermissionService.PERM_VIEW);
        PermissionEntry eDownload = permissionService.getPermission(username, pathStr, PermissionService.PERM_DOWNLOAD);
        PermissionEntry eEdit = permissionService.getPermission(username, pathStr, PermissionService.PERM_EDIT);

        permViewBox.setSelected(eView != null ? eView.isAllowed() : defView);
        permDownloadBox.setSelected(eDownload != null ? eDownload.isAllowed() : defDownload);
        permEditBox.setSelected(eEdit != null ? eEdit.isAllowed() : defEdit);
    }

    private void setPermissionControlsEnabled(boolean enabled) {
        permUserCombo.setEnabled(enabled);
        permViewBox.setEnabled(enabled);
        permDownloadBox.setEnabled(enabled);
        permEditBox.setEnabled(enabled);
        permSaveBtn.setEnabled(enabled);
    }

    @Override
    public String getTitle() {
        return "Файлова система";
    }

    @Override
    public JComponent getComponent() {
        return this;
    }

    private static class FsNode {

        private final Path path;

        private FsNode(Path path) {
            this.path = path;
        }

        public Path getPath() {
            return path;
        }

        @Override
        public String toString() {
            Path name = path.getFileName();
            return name != null ? name.toString() : path.toString();
        }
    }
}
