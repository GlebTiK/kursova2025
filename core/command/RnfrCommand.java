package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.nio.file.Files;
import java.nio.file.Path;


public class RnfrCommand extends AuthRequiredCommand {

    public RnfrCommand() {
        super("RNFR");
    }

    @Override
    public String getDescription() {
        return "RNFR <path> - specify old name for rename";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: RNFR <path>");
        }

        Path from = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);

        if (!Files.exists(from)) {
            return ResponseDirector.error(550, "File or directory not found");
        }

        try {
            if (Files.isDirectory(from)) {

                if (!session.canViewFile(from) || !session.canDeleteFolder(from)) {
                    return ResponseDirector.error(550, "Permission denied");
                }
            } else {

                if (!session.canViewFile(from) || !session.canEditFile(from)) {
                    return ResponseDirector.error(550, "Permission denied");
                }
            }
        } catch (Exception e) {
            return ResponseDirector.error(550, "Failed to access path: " + e.getMessage());
        }


        session.setRenameFrom(from);
        return ResponseDirector.okSimple(350, "File exists, ready for destination name");
    }
}
