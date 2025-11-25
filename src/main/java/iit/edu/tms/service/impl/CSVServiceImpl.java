package iit.edu.tms.service.impl;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.exception.CSVReadException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.service.CSVService;
import iit.edu.tms.service.result.CSVImportResult;
import iit.edu.tms.service.result.ParseResult;
import iit.edu.tms.service.task.ParticipantParseTask;
import iit.edu.tms.util.LoggerService;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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

        if (!Files.exists(path)) {
            throw new CSVImportException("CSV file not found at path: " + csvPath);
        }

        try {
            if (Files.size(path) == 0) {
                throw new CSVImportException("CSV file is empty.");
            }
        } catch (IOException e) {
            throw new CSVImportException("Error accessing the file: " + e.getMessage(), e);
        }

        // Build initial thread-safe sets seeded with existing repository values.
        // Using ConcurrentHashMap.newKeySet() allows concurrent add/check operations.
        Set<String> participantIds = java.util.concurrent.ConcurrentHashMap.newKeySet();
        Set<String> participantEmails = java.util.concurrent.ConcurrentHashMap.newKeySet();
        participantIds.addAll(repository.getAllParticipantIds());
        participantEmails.addAll(repository.getAllParticipantEmails());

        List<Participant> successParticipants = new ArrayList<>();
        List<String> errorIds = new ArrayList<>();
        List<String> duplicateIds = new ArrayList<>();
        List<String> duplicateEmails = new ArrayList<>();

        // Decide thread pool size (tunable). Use at most available processors * 2 as a starting point.
        int cpus = Runtime.getRuntime().availableProcessors();
        int poolSize = Math.max(2, Math.min(32, cpus * 2));
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(poolSize);

        List<java.util.concurrent.Callable<ParseResult>> tasks = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String firstLine = reader.readLine();
            if (firstLine == null || firstLine.trim().isEmpty()) {
                throw new CSVImportException("CSV file is empty.");
            }

            if (firstLine.toLowerCase().contains("email") && !reader.ready()) {
                throw new CSVImportException("No data found in the CSV file after the header.");
            }

            // Build tasks while reading lines. We number lines starting from 2 (if header present).
            String line;
            int lineNumber = 1; // header is line 1 (already read)
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                final String currentLine = line;
                final int currentLineNumber = lineNumber;
                // Create a ParticipantParseTask and add to the tasks list
                tasks.add(new ParticipantParseTask(currentLine, currentLineNumber,
                        participantIds, participantEmails, logger));
            }

            // Submit all tasks and wait for completion
            java.util.List<java.util.concurrent.Future<ParseResult>> futures;
            try {
                futures = pool.invokeAll(tasks);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new CSVImportException("Import interrupted while parsing CSV.", e);
            }

            // Collect results
            for (java.util.concurrent.Future<ParseResult> fut : futures) {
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
                    throw new CSVImportException("Interrupted while collecting parse results.", e);
                } catch (Exception e) {
                    // unexpected: log and record as error
                    logger.log(Level.SEVERE, "Failed to get parse result", e);
                    errorIds.add("Unknown error: " + e.getMessage());
                }
            }

            // Persist results in a single repository call (sequential, main thread)
            if (!successParticipants.isEmpty()) {
                repository.saveAllParticipants(successParticipants);
            }

        } catch (java.nio.charset.MalformedInputException e) {
            throw new CSVImportException("CSV file contains invalid characters or is not encoded in UTF-8. Please check the encoding of the file and re-save it in UTF-8 format.", e);
        } catch (IOException e) {
            throw new CSVReadException("Failed to read CSV file: " + e.getMessage(), e);
        } finally {
            // Shutdown thread pool
            pool.shutdown();
        }

        return new CSVImportResult(successParticipants, errorIds, duplicateIds, duplicateEmails);
    }
}
