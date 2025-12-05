package iit.edu.tms.service.impl;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.service.CSVService;
import iit.edu.tms.service.result.CSVImportResult;
import iit.edu.tms.service.result.ParseResult;
import iit.edu.tms.service.task.ParticipantParseTask;
import iit.edu.tms.util.LoggerService;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;

import static java.util.concurrent.Executors.newFixedThreadPool;

public class CSVServiceImpl implements CSVService {
    // Logger instance for CSVService
    private static final Logger logger = LoggerService.getLogger(CSVServiceImpl.class);
    // Participant Repository
    private final ParticipantRepository repository;

    // Constructor to inject ParticipantRepository instance
    public CSVServiceImpl(ParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public CSVImportResult importParticipantsFromCSV(String csvPath) throws CSVImportException {
        Path path = Path.of(csvPath);

        // Check if file exists
        if (!Files.exists(path)) {
            throw new CSVImportException(String.format("CSV file not found at path: '%s'. Please verify the file path exists.", csvPath));
        }

        // Check if file is empty
        try {
            if (Files.size(path) == 0) {
                throw new CSVImportException("CSV file is empty. Please provide a file with participant data.");
            }
        } catch (IOException e) {
            throw new CSVImportException(String.format("Error accessing the file: %s", e.getMessage()), e);
        }

        // Build initial thread-safe sets seeded with existing repository values.
        Set<String> participantIds = ConcurrentHashMap.newKeySet();
        Set<String> participantEmails = ConcurrentHashMap.newKeySet();
        participantIds.addAll(repository.getAllParticipantIds());
        participantEmails.addAll(repository.getAllParticipantEmails());

        // Lists to track import results
        List<Participant> successParticipants = new ArrayList<>();
        List<String> errorIds = new ArrayList<>();
        List<String> duplicateIds = new ArrayList<>();
        List<String> duplicateEmails = new ArrayList<>();

        // Decide thread pool size (tunable). Use at most available processors * 2 as a starting point.
        int cpus = Runtime.getRuntime().availableProcessors();
        int poolSize = Math.max(2, Math.min(32, cpus * 2));
        ExecutorService pool = newFixedThreadPool(poolSize);

        List<Callable<ParseResult>> tasks = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            // Read header line
            String firstLine = reader.readLine();
            if (firstLine == null || firstLine.trim().isEmpty()) {
                throw new CSVImportException("CSV file is empty. Please provide a file with participant data.");
            }

            // Check if CSV contains only header
            if (firstLine.toLowerCase().contains("email") && !reader.ready()) {
                throw new CSVImportException("No participant data found in CSV file after the header row.");
            }

            // Build tasks while reading lines. We number lines starting from 2 (if header present).
            String line;
            int lineNumber = 1; // header is line 1 (already read)
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                final String currentLine = line;
                final int currentLineNumber = lineNumber;
                // Create a ParticipantParseTask and add to the tasks list

                // SQ UPD - 2.1.7.1
                tasks.add(new ParticipantParseTask(currentLine, currentLineNumber, participantIds, participantEmails, logger));
            }

            // Submit all tasks and wait for completion
            List<Future<ParseResult>> futures;
            try {
                futures = pool.invokeAll(tasks);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CSVImportException("CSV import was interrupted. Please try again.", e);
            }

            // Collect results
            for (Future<ParseResult> fut : futures) {
                try {
                    ParseResult r = fut.get(); // should not block long because invokeAll finished
                    if (r == null) continue;

                    if (r.isSuccess()) {
                        successParticipants.add(r.participant());
                    } else if (r.isError()) {
                        errorIds.add(r.errorMessage());
                    } else if (r.isDuplicateBoth()) {
                        duplicateIds.add(r.duplicateId());
                        duplicateEmails.add(r.duplicateEmail());
                    } else if (r.isDuplicateId()) {
                        duplicateIds.add(r.duplicateId());
                    } else if (r.isDuplicateEmail()) {
                        duplicateEmails.add(r.duplicateEmail());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new CSVImportException("CSV parsing was interrupted while collecting results.", e);
                } catch (Exception e) {
                    // unexpected: log and record as error
                    logger.log(Level.SEVERE, "Failed to get parse result", e);
                    errorIds.add("Unknown error: " + e.getMessage());
                }
            }

            // Persist results in a single repository call (sequential, main thread)
            if (!successParticipants.isEmpty()) {
                // SQ UPD - 2.1.7.2
                repository.saveAllParticipants(successParticipants);
            }

        // SQ UPD - 2.1.7.3
        } catch (MalformedInputException e) {
            // Handle malformed or invalid input
            throw new CSVImportException("CSV file contains invalid characters or is not encoded in UTF-8. Please check the file encoding and re-save it in UTF-8 format.", e);
        } catch (IOException e) {
            // Handle file handling errors gracefully
            throw new CSVImportException(String.format("Failed to read CSV file: %s", e.getMessage()), e);
        } finally {
            // Shutdown thread pool
            pool.shutdown();
        }

        return new CSVImportResult(successParticipants, errorIds, duplicateIds, duplicateEmails); // SQ UPD - 2.1.8
    }
}
