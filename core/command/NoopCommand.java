package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;


public class NoopCommand extends AbstractCommand {

    public NoopCommand() {
        super("NOOP");
    }

    @Override
    public String getDescription() {
        return "NOOP - keep connection alive";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        return ResponseDirector.okSimple(200, "NOOP ok");
    }
}
