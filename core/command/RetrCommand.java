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


public class RetrCommand extends AuthRequiredCommand {

    public RetrCommand() {
        super("RETR");
    }

    @Override
    public String getDescription() {
        return "RETR <file> - download file from server";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: RETR <file>");
        }


        Path target = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);


        if (!Files.exists(target)) {
            return ResponseDirector.error(550, "No such file");
        }
        if (Files.isDirectory(target)) {
            return ResponseDirector.error(550, "Not a plain file");
        }


        if (!session.canViewFile(target) || !session.canDownloadFile(target)) {
            return ResponseDirector.error(550, "Permission denied");
        }

        Socket dataSocket = null;
        try {
            dataSocket = session.openDataConnection();
            if (dataSocket == null) {
                return ResponseDirector.error(425, "Use EPSV or EPRT first");
            }


            session.send(ResponseDirector.okSimple(
                    150, "Opening data connection for file download"));

            try (InputStream in = Files.newInputStream(target);
                 OutputStream out = dataSocket.getOutputStream()) {

                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);

                    session.throttleDownloadBytes(read);
                }
                out.flush();
            }

            try {
                dataSocket.shutdownOutput();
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
            return ResponseDirector.error(550, "Failed to retrieve file: " + e.getMessage());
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
