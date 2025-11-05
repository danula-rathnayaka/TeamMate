package iit.edu.tms.service.impl;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.exception.CSVReadException;
import iit.edu.tms.model.CSVImportResult;
import iit.edu.tms.model.Participant;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.service.CSVService;
import iit.edu.tms.util.CSVParticipantParser;
import iit.edu.tms.util.LoggerService;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CSVServiceImpl implements CSVService {
    private static final Logger logger = LoggerService.getLogger(CSVServiceImpl.class);
    private final ParticipantRepository repository;

    // Constructor to inject ParticipantRepository instance
    public CSVServiceImpl(ParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public CSVImportResult importParticipantsFromCSV(String csvPath) throws CSVImportException {
        Path path = Path.of(csvPath);

        // Check if the CSV file exists. If not, throw an exception
        if (!Files.exists(path)) {
            throw new CSVImportException("CSV file not found at path: " + csvPath);
        }

        // Check if the file is empty (before even reading it)
        try {
            if (Files.size(path) == 0) {
                throw new CSVImportException("CSV file is empty.");
            }
        } catch (IOException e) {
            throw new CSVImportException("Error accessing the file: " + e.getMessage(), e);
        }

        // Set up a collection of existing participant IDs and emails from the repository to check for duplicates
        Set<String> participantIds = new HashSet<>(repository.getAllParticipantIds());
        Set<String> participantEmails = new HashSet<>(repository.getAllParticipantEmails());

        // Initialize lists to store results
        List<Participant> successParticipants = new ArrayList<>();
        List<String> successIds = new ArrayList<>();
        List<String> errorIds = new ArrayList<>();
        List<String> duplicateIds = new ArrayList<>();
        List<String> duplicateEmails = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String firstLine = reader.readLine();

            // If the first line is null or empty, throw an exception indicating the CSV is empty
            if (firstLine == null || firstLine.trim().isEmpty()) {
                throw new CSVImportException("CSV file is empty.");
            }

            // Check if there is no actual data after the header, if no data is found, throw an exception
            if (firstLine.toLowerCase().contains("email") && !reader.ready()) {
                throw new CSVImportException("No data found in the CSV file after the header.");
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Skip empty lines
                if (line.trim().isEmpty()) continue;

                try {
                    // Split the line by commas to extract columns and parse the participant data
                    String[] cols = line.split(",", -1);
                    Participant p = CSVParticipantParser.parse(cols, lineNumber);

                    // Check if the participant already exists (by ID or email)
                    boolean isDuplicate = false;
                    if (participantIds.contains(p.getId())) {
                        duplicateIds.add(p.getId());
                        isDuplicate = true;
                    }
                    if (participantEmails.contains(p.getEmail())) {
                        duplicateEmails.add(p.getEmail());
                        isDuplicate = true;
                    }

                    // Skip duplicates (ID and Email) and continue to the next line
                    if (isDuplicate) continue;

                    // Add the successfully parsed participant to the result lists
                    successParticipants.add(p);
                    successIds.add(p.getId());

                    // Track the participant ID and email in the sets to prevent further duplicates
                    participantIds.add(p.getId());
                    participantEmails.add(p.getEmail());

                } catch (CSVImportException ex) {
                    // If an error occurs while parsing a participant log the error
                    errorIds.add(ex.getMessage());
                } catch (Exception ex) {
                    // Catch-all for any unexpected runtime errors and prevents the program from crashing in worst-case scenario
                    errorIds.add("Line " + lineNumber + ": " + ex.getMessage());
                    logger.log(Level.SEVERE, "Unexpected error at line " + lineNumber, ex);
                }
            }

            // Save all successfully parsed participants to the repository
            repository.saveAllParticipants(successParticipants);

        } catch (MalformedInputException e) {
            // Handle the case where the CSV file has encoding issues
            throw new CSVImportException("CSV file contains invalid characters or is not encoded in UTF-8. Please check the encoding of the file and re-save it in UTF-8 format.", e);
        } catch (IOException e) {
            // If an I/O error occurs throw a CSVReadException
            throw new CSVReadException("Failed to read CSV file: " + e.getMessage(), e);
        }

        // Return a summary of the import process
        return new CSVImportResult(successIds, errorIds, duplicateIds, duplicateEmails);
    }
}
