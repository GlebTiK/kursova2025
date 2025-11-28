package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;


public class StorCommand extends AuthRequiredCommand {

    public StorCommand() {
        super("STOR");
    }

    @Override
    public String getDescription() {
        return "STOR <file> - upload file to server";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: STOR <file>");
        }

        Path target = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);
        Path parent = target.getParent();
        if (parent == null || !session.getFsService().isDirectoryWithinRoot(parent)) {
            return ResponseDirector.error(550, "Invalid target path");
        }

        try {
            boolean exists = Files.exists(target);
            if (exists && Files.isDirectory(target)) {
                return ResponseDirector.error(550, "Cannot overwrite directory");
            }

            if (exists) {

                if (!session.canViewFile(target) || !session.canEditFile(target)) {
                    return ResponseDirector.error(550, "Permission denied");
                }
            } else {

                if (!session.canViewFile(parent) || !session.canCreateInFolder(parent)) {
                    return ResponseDirector.error(550, "Permission denied");
                }
                if (!Files.exists(parent)) {
                    Files.createDirectories(parent);
                }
            }
        } catch (IOException e) {
            return ResponseDirector.error(550, "Failed to prepare target file: " + e.getMessage());
        }

        Socket dataSocket = null;
        try {
            dataSocket = session.openDataConnection();
            if (dataSocket == null) {
                return ResponseDirector.error(425, "Use EPSV or EPRT first");
            }


            session.send(ResponseDirector.okSimple(
                    150, "Opening data connection for file upload"));

            try (InputStream in = dataSocket.getInputStream();
                 OutputStream out = Files.newOutputStream(
                         target,
                         StandardOpenOption.CREATE,
                         StandardOpenOption.TRUNCATE_EXISTING)) {

                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);

                    session.throttleUploadBytes(read);
                }
                out.flush();
            }

            try {
                dataSocket.shutdownInput();
            } catch (IOException ignored) {
            }

            try {
                dataSocket.close();
                dataSocket = null;
            } catch (IOException ignored) {
            }


            session.send(ResponseDirector.okSimple(226, "Transfer complete"));

            return null;
        } catch (IOException e) {
            return ResponseDirector.error(550, "Failed to store file: " + e.getMessage());
        } finally {
            if (dataSocket != null) {
                try {
                    dataSocket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
