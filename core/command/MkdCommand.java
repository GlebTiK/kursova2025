package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public class MkdCommand extends AuthRequiredCommand {

    public MkdCommand() {
        super("MKD");
    }

    @Override
    public String getDescription() {
        return "MKD <dir> - create directory";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: MKD <directory>");
        }
        Path dir = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);
        Path parent = dir.getParent();
        if (parent == null || !session.getFsService().isDirectoryWithinRoot(parent)) {
            return ResponseDirector.error(550, "Invalid directory");
        }

        if (!session.canViewFile(parent) || !session.canCreateInFolder(parent)) {
            return ResponseDirector.error(550, "Permission denied");
        }
        try {
            Files.createDirectories(dir);
            return ResponseDirector.okSimple(257, "Directory created: " + dir.getFileName());
        } catch (IOException e) {
            return ResponseDirector.error(550, "Failed to create directory: " + e.getMessage());
        }
    }
}
