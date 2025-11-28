package ua.kpi.ftpserver.core.command;

import ua.kpi.ftpserver.core.session.Session;
import ua.kpi.ftpserver.core.session.TransferType;
import ua.kpi.ftpserver.response.Response;
import ua.kpi.ftpserver.response.ResponseDirector;


public class TypeCommand extends AbstractCommand {

    public TypeCommand() {
        super("TYPE");
    }

    @Override
    public String getDescription() {
        return "TYPE <A|I> - set transfer type (ASCII / binary)";
    }

    @Override
    protected Response doExec(Session session, String[] args) {
        if (args.length != 1) {
            return ResponseDirector.error(501, "Syntax: TYPE <A|I>");
        }
        String mode = args[0].toUpperCase();
        if ("A".equals(mode)) {
            session.setTransferType(TransferType.ASCII);
            return ResponseDirector.okSimple(200, "Type set to ASCII");
        } else if ("I".equals(mode)) {
            session.setTransferType(TransferType.BINARY);
            return ResponseDirector.okSimple(200, "Type set to binary");
        } else {
            return ResponseDirector.error(504, "TYPE only supports A or I");
        }
    }
}
