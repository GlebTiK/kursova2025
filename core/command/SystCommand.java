package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;


public class SystCommand extends AbstractCommand {

    public SystCommand() {
        super("SYST");
    }

    @Override
    public String getDescription() {
        return "SYST - show system type";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        return ResponseDirector.okSimple(215, "UNIX Type: L8");
    }
}
