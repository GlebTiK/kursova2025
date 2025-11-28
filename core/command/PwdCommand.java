package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;

import java.nio.file.Path;


public class PwdCommand extends AuthRequiredCommand {

    public PwdCommand() {
        super("PWD");
    }

    @Override
    public String getDescription() {
        return "PWD - print working directory";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        Path cwd = session.getCurrentDir();
        return ResponseDirector.okSimple(257, cwd.toString() + " is current directory");
    }
}
