package iit.edu.tms.controller;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.exception.ConfigurationException;
import iit.edu.tms.service.CSVService;
import iit.edu.tms.service.result.CSVImportResult;
import iit.edu.tms.util.CLIInputHandler;
import iit.edu.tms.util.LoggerService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CSVController {
    private static final Logger logger = LoggerService.getLogger(CSVController.class);
    private final CSVService service;

    public CSVController(CSVService service) {
        this.service = service;
    }

    public void importFromCSV() {
        System.out.println("\n== Import Participants from CSV ==");

        OrganizerSession session = null;
        try {
            session = new OrganizerSession();
        } catch (ConfigurationException e) {
            System.out.println("Authentication failed: " + e.getMessage());
            logger.log(Level.SEVERE, "Authentication failed: ", e);
            return;
        }

        String pwd = CLIInputHandler.getValidatedInput("Enter organizer password: ", s -> !s.isBlank(), "Password cannot be empty");

        if (!session.login(pwd)) {
            System.out.println("Invalid password, access denied.");
            return;
        }

        System.out.println("Success, access granted.");

        String csvPath = CLIInputHandler.getValidatedInput("Please enter CSV file path to import: ", input -> !input.contains("\"") && Files.exists(Path.of(input)) && input.toLowerCase().endsWith(".csv"), "Invalid path. Please enter a valid .csv file path.");

        handleCSVImport(csvPath);

        session.logout();
    }

    private void handleCSVImport(String csvPath) {
        try {
            CSVImportResult result = service.importParticipantsFromCSV(csvPath);

            System.out.println("\n=== CSV Import Summary ===");
            System.out.println(result);

            logger.info("CSV import completed successfully: " + csvPath);
        } catch (CSVImportException e) {
            System.out.println("CSV import failed: " + e.getMessage());
            logger.log(Level.INFO, "CSV import failed: ", e);
        } catch (Exception e) {
            // Catch-all for any unexpected runtime errors and prevents the program from crashing in worst-case scenario
            System.out.println("\nAn unexpected error occurred. Please try again.");
            System.out.println("If the problem persists, please contact system support.");
            logger.log(Level.SEVERE, "An unexpected error occurred during CSV importing.", e);
        }
    }
}
