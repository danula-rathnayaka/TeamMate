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
    // Logger instance
    private static final Logger logger = LoggerService.getLogger(CSVController.class);
    // CSV service
    private final CSVService service;

    // Constructor inject the service
    public CSVController(CSVService service) {
        this.service = service;
    }

    public void importFromCSV() {
        System.out.println("\n== Import Participants from CSV ==");

        // Load configuration and create session
        OrganizerSession session = null;
        try {
            session = new OrganizerSession(); // SQ UPD - 2.1.1
        } catch (ConfigurationException e) {
            System.out.println("Authentication failed: " + e.getMessage());
            logger.log(Level.SEVERE, "Authentication failed: ", e);
            return; // Stop if config can't load
        }

        // Request organizer password from user
        // SQ UPD - 2.1.2 & 2.1.2.1
        String pwd = CLIInputHandler.getValidatedInput("Enter organizer password: ", s -> !s.isBlank(), "Password cannot be empty");

        // Authenticate password
        boolean loginSuccess = session.login(pwd); // SQ UPD - 2.1.3 & 2.1.3.1

        if (!loginSuccess) {
            // Failed login
            System.out.println("Invalid password, access denied."); // SQ UPD - 2.1.4
        } else {
            // Successful login
            System.out.println("Success, access granted.");

            // Ask for CSV file path
            // SQ UPD - 2.1.5 & 2.1.5.1
            String csvPath = CLIInputHandler.getValidatedInput("Please enter CSV file path to import: ", input -> !input.contains("\"") && Files.exists(Path.of(input)) && input.toLowerCase().endsWith(".csv"), "Invalid path. Please enter a valid .csv file path.");

            // Process CSV file
            handleCSVImport(csvPath); // SQ UPD - 2.1.6

            // Logout organizer after operation
            session.logout(); // SQ UPD - 2.1.10
        }
    }

    private void handleCSVImport(String csvPath) {
        try {
            // Import participants from file
            CSVImportResult result = service.importParticipantsFromCSV(csvPath); // SQ UPD - 2.1.7

            // Display results of import
            System.out.println("\n=== CSV Import Summary ===");
            System.out.println(result); // SQ UPD - 2.1.9

            logger.info("CSV import completed successfully: " + csvPath);
        } catch (CSVImportException e) {
            // Handles expected CSV import errors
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
