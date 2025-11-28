package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.nio.file.Path;


public class CwdCommand extends AuthRequiredCommand {

    public CwdCommand() {
        super("CWD");
    }

    @Override
    public String getDescription() {
        return "CWD <path> - change working directory";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: CWD <path>");
        }
        Path newDir = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);
        if (!session.getFsService().isDirectoryWithinRoot(newDir)) {
            return ResponseDirector.error(550, "No such directory");
        }

        if (!session.canViewFile(newDir)) {
            return ResponseDirector.error(550, "Permission denied");
        }
        session.setCurrentDir(newDir);
        return ResponseDirector.okSimple(250, "Directory changed");
    }
}
