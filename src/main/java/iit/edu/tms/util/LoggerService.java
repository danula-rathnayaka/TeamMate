package iit.edu.tms.util;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.*;

public final class LoggerService {
    // Directory where log files will be stored
    private static final String LOG_DIR = "logs";

    // Log file name
    private static final String LOG_FILE = LOG_DIR + "/app.log";

    // Flag to ensure logger is initialized only once (thread-safe)
    private static volatile boolean initialized = false;

    // Private constructor to prevent instantiation
    private LoggerService() {
    }

    public static Logger getLogger(Class<?> clazz) {
        // Double-checked locking to ensure thread-safe lazy initialization
        if (!initialized) {
            synchronized (LoggerService.class) {
                if (!initialized) {
                    initGlobalLogger(); // Initialize log directory, handlers, and formatters
                    initialized = true;
                }
            }
        }
        return Logger.getLogger(clazz.getName());
    }

    private static void initGlobalLogger() {
        try {
            // Ensure the log directory exists
            Path dir = Paths.get(LOG_DIR);
            if (!Files.exists(dir)) Files.createDirectories(dir);

            // Remove default console handlers to avoid duplicate logs
            Logger root = Logger.getLogger("");
            for (Handler h : root.getHandlers()) root.removeHandler(h);

            // Create a file handler that appends to the log file
            NoRotateFileHandler fileHandler = new NoRotateFileHandler(LOG_FILE, true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new FileFormatter());

            // Attach handler to the root logger so all loggers inherit it
            root.setUseParentHandlers(false);
            root.addHandler(fileHandler);
            root.setLevel(Level.ALL);

            // Ensure that the handler flushes and closes at JVM shutdown
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                for (Handler h : root.getHandlers()) {
                    try {
                        h.flush();
                        h.close();
                    } catch (Exception e) {
                        System.err.println("Error closing handler during shutdown: " + e.getMessage());
                    }
                }
            }, "logger-shutdown-hook"));

        } catch (IOException e) {
            System.err.println("LoggerService initialization failed: " + e.getMessage());
        }
    }

    private static final class NoRotateFileHandler extends StreamHandler {
        // Constructor accepts file path and append flag
        NoRotateFileHandler(String path, boolean append) throws IOException {
            setOutputStream(Files.newOutputStream(Paths.get(path), append ? new java.nio.file.StandardOpenOption[]{java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.WRITE, java.nio.file.StandardOpenOption.APPEND} : new java.nio.file.StandardOpenOption[]{java.nio.file.StandardOpenOption.CREATE_NEW, java.nio.file.StandardOpenOption.WRITE}));
        }

        @Override
        public synchronized void publish(LogRecord record) {
            super.publish(record);
            flush(); // Ensure logs are immediately written
        }

        @Override
        public synchronized void close() {
            try {
                super.close();
            } catch (Exception e) {
                System.err.println("Error closing file handler: " + e.getMessage());
            }
        }
    }

    private static final class FileFormatter extends Formatter {
        // Format for the timestamp
        private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        @Override
        public String format(LogRecord record) {
            String timestamp = sdf.format(new Date(record.getMillis()));
            String level = record.getLevel().getName();
            String loggerName = record.getLoggerName();
            String message = formatMessage(record);

            String throwable = "";
            if (record.getThrown() != null) {
                // Convert stack trace to string if an exception is present
                StringWriter sw = new StringWriter();
                record.getThrown().printStackTrace(new PrintWriter(sw));
                throwable = sw.toString();
            }

            // Return formatted log entry with newline
            return String.format("[%s] [%s] [%s] %s%n%s", timestamp, level, loggerName, message, throwable);
        }
    }
}
