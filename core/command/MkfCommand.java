package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public class MkfCommand extends AuthRequiredCommand {

    public MkfCommand() {
        super("MKF");
    }

    @Override
    public String getDescription() {
        return "MKF <file> - create empty file";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: MKF <file>");
        }
        Path file = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);
        Path parent = file.getParent();
        if (parent == null || !session.getFsService().isDirectoryWithinRoot(parent)) {
            return ResponseDirector.error(550, "Invalid target path");
        }

        if (!session.canViewFile(parent) || !session.canCreateInFolder(parent)) {
            return ResponseDirector.error(550, "Permission denied");
        }
        try {
            if (!Files.exists(file)) {
                Files.createFile(file);
                return ResponseDirector.okSimple(257, "File created: " + file.getFileName());
            } else {
                return ResponseDirector.error(550, "File already exists");
            }
        } catch (IOException e) {
            return ResponseDirector.error(550, "Failed to create file: " + e.getMessage());
        }
    }
}
