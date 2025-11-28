package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;
import ua.kpi.ftpserver.service.UserService;


public class UserCommand extends AbstractCommand {

    private final UserService userService;

    public UserCommand(UserService userService) {
        super("USER");
        this.userService = userService;
    }

    @Override
    public String getDescription() {
        return "USER <name> - specify username";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: USER <name>");
        }
        String name = args[0];
        if (!userService.userExists(name)) {
            session.setPendingUser(null);
            return ResponseDirector.error(530, "User not found");
        }
        session.setPendingUser(name);
        return ResponseDirector.okSimple(331, "User name ok, need password");
    }
}
