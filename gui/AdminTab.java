package ua.kpi.ftpserver.gui;

import javax.swing.JComponent;

public interface AdminTab {

    String getTitle();

    JComponent getComponent();

    default void onShow() {

    }
}
