package ua.kpi.ftpserver.model;

public class DefaultPermissions {

    private boolean ownerView;
    private boolean ownerDownload;
    private boolean ownerEdit;

    private boolean othersView;
    private boolean othersDownload;
    private boolean othersEdit;

    public DefaultPermissions() {
    }

    public boolean isOwnerView() {
        return ownerView;
    }

    public void setOwnerView(boolean ownerView) {
        this.ownerView = ownerView;
    }

    public boolean isOwnerDownload() {
        return ownerDownload;
    }

    public void setOwnerDownload(boolean ownerDownload) {
        this.ownerDownload = ownerDownload;
    }

    public boolean isOwnerEdit() {
        return ownerEdit;
    }

    public void setOwnerEdit(boolean ownerEdit) {
        this.ownerEdit = ownerEdit;
    }

    public boolean isOthersView() {
        return othersView;
    }

    public void setOthersView(boolean othersView) {
        this.othersView = othersView;
    }

    public boolean isOthersDownload() {
        return othersDownload;
    }

    public void setOthersDownload(boolean othersDownload) {
        this.othersDownload = othersDownload;
    }

    public boolean isOthersEdit() {
        return othersEdit;
    }

    public void setOthersEdit(boolean othersEdit) {
        this.othersEdit = othersEdit;
    }
}
