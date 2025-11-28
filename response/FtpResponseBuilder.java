package ua.kpi.ftpserver.response;

import java.util.ArrayList;
import java.util.List;

public class FtpResponseBuilder implements ResponseBuilder {

    private int code;
    private final List<String> lines = new ArrayList<>();

    @Override
    public ResponseBuilder code(int code) {
        this.code = code;
        return this;
    }

    @Override
    public ResponseBuilder line(String line) {
        lines.add(line);
        return this;
    }

    @Override
    public Response build() {
        return new Response(code, lines);
    }
}
