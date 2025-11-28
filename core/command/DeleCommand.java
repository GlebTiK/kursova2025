package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public class DeleCommand extends AuthRequiredCommand {

    public DeleCommand() {
        super("DELE");
    }

    @Override
    public String getDescription() {
        return "DELE <file> - delete a file";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: DELE <file>");
        }

        Path file = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);


        if (!Files.exists(file) || Files.isDirectory(file)) {
            return ResponseDirector.error(550, "No such file");
        }

        if (!session.canViewFile(file) || !session.canDeleteFile(file)) {
            return ResponseDirector.error(550, "Permission denied");
        }

        try {
            Files.delete(file);
            return ResponseDirector.okSimple(250, "File deleted");
        } catch (IOException e) {
            return ResponseDirector.error(550, "Failed to delete file: " + e.getMessage());
        }
    }
}
