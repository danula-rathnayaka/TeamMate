package iit.edu.tms.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class LoggerService {
    private static volatile boolean configured = false;

    private LoggerService() {
    }

    public static Logger getLogger(Class<?> clazz) {
        Logger logger = Logger.getLogger(clazz.getName());
        configureLogger(logger);
        return logger;
    }

    private static void configureLogger(Logger logger) {
        if (configured) return;
        synchronized (LoggerService.class) {
            if (configured) return;
            try {
                Files.createDirectories(Paths.get("logs"));

                FileHandler fileHandler = new FileHandler("logs/app.log", true);
                fileHandler.setLevel(Level.ALL);
                fileHandler.setFormatter(new SimpleFormatter());

                logger.setUseParentHandlers(false);
                logger.addHandler(fileHandler);
                logger.setLevel(Level.ALL);
                configured = true;
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Failed to initialize file handler", e);
            }
        }
    }
}
