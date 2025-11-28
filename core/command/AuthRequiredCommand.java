package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;


public abstract class AuthRequiredCommand extends AbstractCommand {

    protected AuthRequiredCommand(String name) {
        super(name);
    }

    @Override
    protected Response validate(Session session, String[] args) {
        if (!session.isAuthenticated()) {
            return ResponseDirector.error(530, "Please login with USER and PASS");
        }
        return null;
    }
}
