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

/**
 * Central logger utility.
 * Single file (no rotation), SEVERE -> console, all levels -> file.
 * Ensures handlers are flushed on JVM shutdown.
 */
public final class LoggerService {
    private static final String LOG_DIR = "logs";
    private static final String LOG_FILE = LOG_DIR + "/app.log";
    private static volatile boolean initialized = false;

    private LoggerService() {}

    public static Logger getLogger(Class<?> clazz) {
        if (!initialized) {
            synchronized (LoggerService.class) {
                if (!initialized) {
                    initGlobalLogger();
                    initialized = true;
                }
            }
        }
        return Logger.getLogger(clazz.getName());
    }

    private static void initGlobalLogger() {
        try {
            Path dir = Paths.get(LOG_DIR);
            if (!Files.exists(dir)) Files.createDirectories(dir);

            // Remove default root handlers (avoid console spam)
            Logger root = Logger.getLogger("");
            for (Handler h : root.getHandlers()) root.removeHandler(h);

            // File handler - single writer, no rotation
            NoRotateFileHandler fileHandler = new NoRotateFileHandler(LOG_FILE, true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new FileFormatter());

            // Console handler - print only SEVERE to console (user-facing)
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.SEVERE);
            consoleHandler.setFormatter(new ConsoleFormatter());

            // Attach handlers to root logger so all loggers inherit them
            root.setUseParentHandlers(false);
            root.addHandler(fileHandler);
            root.addHandler(consoleHandler);
            root.setLevel(Level.ALL);

            // Ensure flush/close at shutdown
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                for (Handler h : root.getHandlers()) {
                    try {
                        h.flush();
                        h.close();
                    } catch (Exception ignored) {}
                }
            }, "logger-shutdown-hook"));

        } catch (IOException e) {
            System.err.println("LoggerService initialization failed: " + e.getMessage());
        }
    }

    private static final class NoRotateFileHandler extends StreamHandler {
        NoRotateFileHandler(String path, boolean append) throws IOException {
            setOutputStream(Files.newOutputStream(Paths.get(path),
                    append ? new java.nio.file.StandardOpenOption[] {
                            java.nio.file.StandardOpenOption.CREATE,
                            java.nio.file.StandardOpenOption.WRITE,
                            java.nio.file.StandardOpenOption.APPEND
                    } : new java.nio.file.StandardOpenOption[] {
                            java.nio.file.StandardOpenOption.CREATE_NEW,
                            java.nio.file.StandardOpenOption.WRITE
                    }));
        }

        @Override
        public synchronized void publish(LogRecord record) {
            super.publish(record);
            flush();
        }

        @Override
        public synchronized void close() {
            try {
                super.close();
            } catch (Exception ignored) {}
        }
    }

    private static final class FileFormatter extends Formatter {
        private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        @Override
        public String format(LogRecord record) {
            String timestamp = sdf.format(new Date(record.getMillis()));
            String level = record.getLevel().getName();
            String loggerName = record.getLoggerName();
            String message = formatMessage(record);

            String throwable = "";
            if (record.getThrown() != null) {
                StringWriter sw = new StringWriter();
                record.getThrown().printStackTrace(new PrintWriter(sw));
                throwable = sw.toString();
            }
            return String.format("[%s] [%s] [%s] %s%n%s",
                    timestamp, level, loggerName, message, throwable);
        }
    }

    private static final class ConsoleFormatter extends Formatter {
        @Override
        public String format(LogRecord record) {
            return record.getLevel().getName() + ": " + formatMessage(record) + System.lineSeparator();
        }
    }
}
