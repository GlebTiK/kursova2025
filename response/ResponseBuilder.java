package ua.kpi.ftpserver.response;

public interface ResponseBuilder {

    ResponseBuilder code(int code);

    ResponseBuilder line(String line);

    Response build();
}
