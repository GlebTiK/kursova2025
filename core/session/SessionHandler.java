package ua.kpi.ftpserver.core.session;
import ua.kpi.ftpserver.core.command.CommandRegistry;
import ua.kpi.ftpserver.core.command.AbstractCommand;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;
import ua.kpi.ftpserver.service.UserService;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

public class SessionHandler implements Runnable {

    private final Session session;
    private final UserService userService;
    private final CommandRegistry registry;
    private final AtomicInteger activeConnections;

    public SessionHandler(Session session, UserService userService, AtomicInteger activeConnections) {
        this.session = session;
        this.userService = userService;
        this.registry = new CommandRegistry(userService);
        this.activeConnections = activeConnections;
    }

    @Override
    public void run() {
        try {

            session.send(ResponseDirector.okSimple(220, "Simple FTP server ready"));

            String line;
            while ((line = session.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(" ");
                String cmdName = parts[0].toUpperCase();
                String[] args = new String[parts.length - 1];
                System.arraycopy(parts, 1, args, 0, args.length);

                AbstractCommand cmd = registry.get(cmdName);
                if (cmd == null) {
                    session.send(ResponseDirector.error(502, "Command not implemented"));
                    continue;
                }

                Response resp = cmd.execute(session, args);

                if (resp != null) {
                    session.send(resp);
                }

                if ("QUIT".equals(cmdName)) {
                    break;
                }
            }
        } catch (IOException e) {
            session.getLogService().log("Session error: " + e.getMessage());
        } finally {
            session.close();
            if (activeConnections != null) {
                activeConnections.decrementAndGet();
            }
        }
    }
}
