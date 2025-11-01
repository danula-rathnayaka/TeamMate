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

    public CSVServiceImpl(ParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public CSVImportResult importParticipantsFromCSV(String csvPath) throws CSVImportException {
        Path path = Path.of(csvPath);
        if (!Files.exists(path)) throw new CSVImportException("CSV file not found at path: " + csvPath);

        Set<String> participantIds = new HashSet<>(repository.getAllParticipantIds());
        Set<String> participantEmails = new HashSet<>(repository.getAllParticipantEmails());

        List<Participant> successParticipants = new ArrayList<>();
        List<String> successIds = new ArrayList<>();
        List<String> errorIds = new ArrayList<>();
        List<String> duplicateIds = new ArrayList<>();
        List<String> duplicateEmails = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.toLowerCase().contains("email")) continue;

                try {
                    String[] cols = line.split(",", -1);
                    Participant p = CSVParticipantParser.parse(cols, lineNumber);

                    boolean isDuplicate = false;
                    if (participantIds.contains(p.getId())) {
                        duplicateIds.add(p.getId());
                        isDuplicate = true;
                    }
                    if (participantEmails.contains(p.getEmail())) {
                        duplicateEmails.add(p.getEmail());
                        isDuplicate = true;
                    }
                    if (isDuplicate) continue;

                    successParticipants.add(p);
                    successIds.add(p.getId());
                    participantIds.add(p.getId());
                    participantEmails.add(p.getEmail());

                } catch (CSVImportException ex) {
                    errorIds.add(ex.getMessage());
                    logger.log(Level.WARNING, ex.getMessage());
                } catch (Exception ex) {
                    errorIds.add("Line " + lineNumber + ": " + ex.getMessage());
                    logger.log(Level.SEVERE, "Unexpected error at line " + lineNumber, ex);
                }
            }

            repository.saveAllParticipants(successParticipants);

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error reading CSV file: " + csvPath, e);
            throw new CSVReadException("Failed to read CSV file: " + e.getMessage(), e);
        }

        return new CSVImportResult(successIds, errorIds, duplicateIds, duplicateEmails);
    }
}
