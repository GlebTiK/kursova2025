package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.io.IOException;


public class EpsvCommand extends AbstractCommand {

    public EpsvCommand() {
        super("EPSV");
    }

    @Override
    public String getDescription() {
        return "EPSV - enter extended passive mode";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        try {
            int port = session.enterPassiveMode();

            String msg = "Entering Extended Passive Mode (|||" + port + "|)";
            return ResponseDirector.okSimple(229, msg);
        } catch (IOException e) {
            return ResponseDirector.error(425, "Can't open passive connection: " + e.getMessage());
        }
    }
}
