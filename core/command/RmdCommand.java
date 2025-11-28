package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;


public class RmdCommand extends AuthRequiredCommand {

    public RmdCommand() {
        super("RMD");
    }

    @Override
    public String getDescription() {
        return "RMD <dir> - remove a directory";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: RMD <dir>");
        }

        Path dir = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);

        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            return ResponseDirector.error(550, "No such directory");
        }


        if (dir.equals(session.getFsService().getRoot())) {
            return ResponseDirector.error(550, "Cannot remove root directory");
        }

        if (!session.canViewFile(dir) || !session.canDeleteFolder(dir)) {
            return ResponseDirector.error(550, "Permission denied");
        }

        try {
            Files.delete(dir);
            return ResponseDirector.okSimple(250, "Directory removed");
        } catch (DirectoryNotEmptyException e) {
            return ResponseDirector.error(550, "Directory not empty");
        } catch (IOException e) {
            return ResponseDirector.error(550, "Failed to remove directory: " + e.getMessage());
        }
    }
}
