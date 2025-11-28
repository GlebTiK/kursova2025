package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.model.User;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;
import ua.kpi.ftpserver.service.UserService;


public class PassCommand extends AbstractCommand {

    private final UserService userService;

    public PassCommand(UserService userService) {
        super("PASS");
        this.userService = userService;
    }

    @Override
    public String getDescription() {
        return "PASS <password> - complete user authentication";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (session.getPendingUser() == null) {
            return ResponseDirector.error(503, "Login with USER first");
        }
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: PASS <password>");
        }
        String password = args[0];
        User user = userService.authenticate(session.getPendingUser(), password);
        if (user == null) {
            session.setPendingUser(null);
            session.setAuthenticated(false);
            return ResponseDirector.error(530, "Authentication failed");
        }
        session.setPendingUser(null);
        session.setAuthenticated(true);
        session.setUser(user);
        session.setCurrentDir(user.getHomeDirectory());
        userService.logSuccessfulLogin(user.getUsername());
        return ResponseDirector.okSimple(230, "User logged in");
    }
}
