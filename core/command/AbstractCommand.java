package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;


public abstract class AbstractCommand {

    private final String name;

    protected AbstractCommand(String name) {
        this.name = name;
    }

    public final String getName() {
        return name;
    }


    public String getDescription() {
        return name + " command";
    }

    public final Response execute(Session session, String[] args) {
        Response preCheck = validate(session, args);
        if (preCheck != null) {
            return preCheck;
        }
        return doExec(session, args);
    }


    protected Response validate(Session session, String[] args) {
        return null;
    }


    protected abstract Response doExec(Session session, String[] args);
}
