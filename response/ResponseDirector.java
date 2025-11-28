package ua.kpi.ftpserver.response;

public class ResponseDirector {

    public static Response okSimple(int code, String message) {
        return new FtpResponseBuilder().code(code).line(message).build();
    }

    public static Response error(int code, String message) {
        return new FtpResponseBuilder().code(code).line(message).build();
    }
}
