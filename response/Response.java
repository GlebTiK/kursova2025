package ua.kpi.ftpserver.response;

import java.util.ArrayList;
import java.util.List;

public class Response {

    private final int code;
    private final List<String> lines;

    public Response(int code, List<String> lines) {
        this.code = code;
        this.lines = new ArrayList<>(lines);
    }

    public int code() {
        return code;
    }

    public List<String> lines() {
        return new ArrayList<>(lines);
    }

    @Override
    public String toString() {
        if (lines.isEmpty()) {
            return code + " \r\n";
        }
        if (lines.size() == 1) {
            return code + " " + lines.get(0) + "\r\n";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            String prefix = (i == lines.size() - 1) ? (code + " ") : (code + "-");
            sb.append(prefix).append(lines.get(i)).append("\r\n");
        }
        return sb.toString();
    }
}
