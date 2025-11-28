package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;


public class EprtCommand extends AbstractCommand {

    public EprtCommand() {
        super("EPRT");
    }

    @Override
    public String getDescription() {
        return "EPRT |af|addr|port| - set active data endpoint (extended PORT)";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: EPRT |af|addr|port|");
        }
        String spec = args[0].trim();
        if (!spec.contains("|")) {
            return ResponseDirector.error(501, "Bad EPRT format");
        }
        String[] parts = spec.split("\\|");
        if (parts.length < 4) {
            return ResponseDirector.error(501, "Bad EPRT format");
        }
        String af = parts[1];
        String addr = parts[2];
        String portStr = parts[3];
        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            return ResponseDirector.error(501, "Bad port in EPRT");
        }
        session.setActiveDataEndpoint(addr, port, af);
        return ResponseDirector.okSimple(200, "EPRT command successful");
    }
}
