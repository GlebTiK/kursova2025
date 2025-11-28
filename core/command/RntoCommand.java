package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;


public class RntoCommand extends AuthRequiredCommand {

    public RntoCommand() {
        super("RNTO");
    }

    @Override
    public String getDescription() {
        return "RNTO <path> - specify new name for rename";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        Path from = session.getRenameFrom();
        if (from == null) {

            return ResponseDirector.error(503, "Bad sequence of commands: RNFR required before RNTO");
        }

        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: RNTO <path>");
        }

        try {
            if (!Files.exists(from)) {
                session.setRenameFrom(null);
                return ResponseDirector.error(550, "Source no longer exists");
            }

            Path to = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);
            Path parent = to.getParent();
            if (parent == null || !session.getFsService().isDirectoryWithinRoot(parent)) {
                session.setRenameFrom(null);
                return ResponseDirector.error(550, "Invalid target path");
            }

            Path fromParent = from.getParent();
            boolean sameParent = (fromParent != null && fromParent.equals(parent));


            if (!sameParent) {
                if (!session.canViewFile(parent) || !session.canCreateInFolder(parent)) {
                    session.setRenameFrom(null);
                    return ResponseDirector.error(550, "Permission denied");
                }
            } else {

                if (!session.canViewFile(from)) {
                    session.setRenameFrom(null);
                    return ResponseDirector.error(550, "Permission denied");
                }
            }

            boolean fromIsDir = Files.isDirectory(from);
            boolean toExists = Files.exists(to);
            if (toExists) {
                boolean toIsDir = Files.isDirectory(to);
                if (fromIsDir != toIsDir) {
                    session.setRenameFrom(null);
                    return ResponseDirector.error(550, "Cannot overwrite path of different type");
                }

                session.setRenameFrom(null);
                return ResponseDirector.error(550, "Target already exists");
            }

            Files.move(from, to);
            session.setRenameFrom(null);
            return ResponseDirector.okSimple(250, "Rename successful");
        } catch (IOException e) {
            session.setRenameFrom(null);
            return ResponseDirector.error(550, "Rename failed: " + e.getMessage());
        }
    }
}
