package ua.kpi.ftpserver.gui;

import ua.kpi.ftpserver.model.DefaultPermissions;
import ua.kpi.ftpserver.service.PermissionService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class DefaultPermissionsPanel extends JPanel {

    private final PermissionService permissionService;

    private final JCheckBox ownerView;
    private final JCheckBox ownerDownload;
    private final JCheckBox ownerEdit;

    private final JCheckBox othersView;
    private final JCheckBox othersDownload;
    private final JCheckBox othersEdit;

    public DefaultPermissionsPanel(PermissionService permissionService) {
        this.permissionService = permissionService;

        this.ownerView = new JCheckBox("Переглядати файли (v)");
        this.ownerDownload = new JCheckBox("Завантажити / показати список файлів у папці (r)");
        this.ownerEdit = new JCheckBox("Редагувати / створити файл у папці / видалити (w)");

        this.othersView = new JCheckBox("Переглядати файли (v)");
        this.othersDownload = new JCheckBox("Завантажити / показати список файлів у папці (r)");
        this.othersEdit = new JCheckBox("Редагувати / створити файл у папці / видалити (w)");

        setLayout(new BorderLayout());
        add(buildContentPanel(), BorderLayout.CENTER);

        loadFromService();
    }

    private JPanel buildContentPanel() {
        JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));

        JPanel ownerPanel = new JPanel();
        ownerPanel.setBorder(new TitledBorder("Власник файлу/папки"));
        ownerPanel.setLayout(new BoxLayout(ownerPanel, BoxLayout.Y_AXIS));
        ownerPanel.add(ownerView);
        ownerPanel.add(ownerDownload);
        ownerPanel.add(ownerEdit);

        JPanel othersPanel = new JPanel();
        othersPanel.setBorder(new TitledBorder("Інші користувачі"));
        othersPanel.setLayout(new BoxLayout(othersPanel, BoxLayout.Y_AXIS));
        othersPanel.add(othersView);
        othersPanel.add(othersDownload);
        othersPanel.add(othersEdit);

        content.add(ownerPanel);
        content.add(othersPanel);

        return content;
    }

    private void loadFromService() {
        DefaultPermissions dp = permissionService.loadDefaultPermissions();

        ownerView.setSelected(dp.isOwnerView());
        ownerDownload.setSelected(dp.isOwnerDownload());
        ownerEdit.setSelected(dp.isOwnerEdit());

        othersView.setSelected(dp.isOthersView());
        othersDownload.setSelected(dp.isOthersDownload());
        othersEdit.setSelected(dp.isOthersEdit());
    }

    public void applyChanges() {
        DefaultPermissions dp = new DefaultPermissions();
        dp.setOwnerView(ownerView.isSelected());
        dp.setOwnerDownload(ownerDownload.isSelected());
        dp.setOwnerEdit(ownerEdit.isSelected());

        dp.setOthersView(othersView.isSelected());
        dp.setOthersDownload(othersDownload.isSelected());
        dp.setOthersEdit(othersEdit.isSelected());

        permissionService.saveDefaultPermissions(dp);
    }
}
