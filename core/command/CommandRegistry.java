package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.service.UserService;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


public class CommandRegistry {

    private final Map<String, AbstractCommand> commands = new HashMap<>();

    public CommandRegistry(UserService userService) {

        commands.put("USER", new UserCommand(userService));
        commands.put("PASS", new PassCommand(userService));


        commands.put("PWD", new PwdCommand());
        commands.put("CWD", new CwdCommand());
        commands.put("LIST", new ListCommand());
        commands.put("MKD", new MkdCommand());
        commands.put("MKF", new MkfCommand());
        commands.put("DELE", new DeleCommand());
        commands.put("RMD", new RmdCommand());
        commands.put("RNFR", new RnfrCommand());
        commands.put("RNTO", new RntoCommand());


        commands.put("TYPE", new TypeCommand());
        commands.put("EPSV", new EpsvCommand());
        commands.put("EPRT", new EprtCommand());


        commands.put("SYST", new SystCommand());
        commands.put("NOOP", new NoopCommand());
        commands.put("QUIT", new QuitCommand());

        commands.put("STOR", new StorCommand());
        commands.put("RETR", new RetrCommand());

        HelpCommand help = new HelpCommand(this);
        commands.put("HELP", help);
        commands.put("?", help);
    }

    public AbstractCommand get(String name) {
        return commands.get(name);
    }

    public Map<String, AbstractCommand> getAll() {
        return Collections.unmodifiableMap(commands);
    }
}
