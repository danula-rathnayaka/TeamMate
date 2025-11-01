package iit.edu.tms.controller;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.model.CSVImportResult;
import iit.edu.tms.service.CSVService;
import iit.edu.tms.util.CLIInputHandler;
import iit.edu.tms.util.LoggerService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

public class CSVController {
    private static final Logger logger = LoggerService.getLogger(CSVController.class);
    private final CSVService service;

    public CSVController(CSVService service) {
        this.service = service;
    }

    public void getCSVFilePath() {
        System.out.println("== Import Participants from CSV ==");

        String csvPath = CLIInputHandler.promptValidated(
                "Please enter CSV file path to import: ",
                input -> Files.exists(Path.of(input)) && input.toLowerCase().endsWith(".csv"),
                "Invalid path. Please enter a valid .csv file path."
        );

        handleCSVImport(csvPath);
    }

    private void handleCSVImport(String csvPath) {
        try {
            CSVImportResult result = service.importParticipantsFromCSV(csvPath);
            System.out.println("\n=== CSV Import Summary ===");
            System.out.println(result);
            logger.info("CSV import completed successfully: " + csvPath);
        } catch (CSVImportException e) {
            System.err.println("CSV import failed: " + e.getMessage());
            logger.severe("CSV import error: " + e.getMessage());
        }
    }
}
