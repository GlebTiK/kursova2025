package ua.kpi.ftpserver.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LogService {

    private static final LogService INSTANCE = new LogService();

    private final List<String> entries = Collections.synchronizedList(new ArrayList<>());

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LogService() {
    }

    public static LogService getInstance() {
        return INSTANCE;
    }

    public void log(String message) {
        String line = "[" + LocalDateTime.now().format(fmt) + "] " + message;
        entries.add(line);
        System.out.println(line);
    }

    public List<String> getEntriesSnapshot() {
        synchronized (entries) {
            return new ArrayList<>(entries);
        }
    }
}
