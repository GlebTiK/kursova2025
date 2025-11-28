package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;


public class ListCommand extends AuthRequiredCommand {

    public ListCommand() {
        super("LIST");
    }

    @Override
    public String getDescription() {
        return "LIST [<dir>] - list directory contents";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        Path dir;
        if (args.length == 0) {
            dir = session.getCurrentDir();
        } else if (args.length == 1) {
            dir = session.getFsService().resolvePath(session.getCurrentDir(), args[0]);
            if (!session.getFsService().isDirectoryWithinRoot(dir)) {
                return ResponseDirector.error(550, "No such directory");
            }
        } else {
            return ResponseDirector.error(501, "Syntax: LIST [<dir>]");
        }

        if (!session.canListFolder(dir)) {
            return ResponseDirector.error(550, "Permission denied");
        }

        Socket dataSocket = null;
        try {
            dataSocket = session.openDataConnection();
            if (dataSocket == null) {
                return ResponseDirector.error(425, "Use EPSV or EPRT first");
            }


            session.send(ResponseDirector.okSimple(150, "Opening data connection for directory list"));

            BufferedWriter out = new BufferedWriter(
                    new OutputStreamWriter(dataSocket.getOutputStream(), StandardCharsets.UTF_8));


            try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
                for (Path p : ds) {
                    if (!session.canViewFile(p)) {
                        continue;
                    }
                    boolean isDir = Files.isDirectory(p);
                    long size = isDir ? 0L : Files.size(p);
                    String perms = (isDir ? "d" : "-") + "rwxr-xr-x";
                    String line = String.format(
                            "%s 1 %s %s %10d Jan 01 00:00 %s",
                            perms,
                            "owner",
                            "group",
                            size,
                            p.getFileName()
                    );
                    out.write(line);
                    out.write("\r\n");
                }
            }

            out.flush();
            try {
                dataSocket.shutdownOutput();
            } catch (IOException ignored) {
            }
            dataSocket.close();
            dataSocket = null;


            session.send(ResponseDirector.okSimple(226, "Directory send OK"));

            return null;
        } catch (IOException e) {
            return ResponseDirector.error(550, "Failed to list directory: " + e.getMessage());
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
