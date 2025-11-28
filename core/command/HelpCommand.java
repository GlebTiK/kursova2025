package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.response.FtpResponseBuilder;
import ua.kpi.ftpserver.response.Response;

import java.util.Map;


public class HelpCommand extends AbstractCommand {

    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        super("HELP");
        this.registry = registry;
    }

    @Override
    public String getDescription() {
        return "HELP or ? - list commands and descriptions";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        FtpResponseBuilder builder = (FtpResponseBuilder) new FtpResponseBuilder().code(214);
        builder.line("Supported commands:");
        for (Map.Entry<String, AbstractCommand> e : registry.getAll().entrySet()) {
            String name = e.getKey();
            AbstractCommand cmd = e.getValue();
            builder.line(name + " - " + cmd.getDescription());
        }
        return builder.build();
    }
}
