package ua.kpi.ftpserver.model;

public class LoginEvent {

    private String username;
    private String loginTime;

    public LoginEvent() {
    }

    public LoginEvent(String username, String loginTime) {
        this.username = username;
        this.loginTime = loginTime;
    }

    public String getUsername() {
        return username;
    }

    public String getLoginTime() {
        return loginTime;
    }
}
