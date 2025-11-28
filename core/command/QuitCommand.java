package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;


public class QuitCommand extends AbstractCommand {

    public QuitCommand() {
        super("QUIT");
    }

    @Override
    public String getDescription() {
        return "QUIT - terminate session";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        return ResponseDirector.okSimple(221, "Goodbye");
    }
}
