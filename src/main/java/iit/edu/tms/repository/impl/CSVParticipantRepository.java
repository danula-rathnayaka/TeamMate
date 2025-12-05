package iit.edu.tms.repository.impl;

import iit.edu.tms.exception.RepositoryException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;
import iit.edu.tms.repository.ParticipantRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class CSVParticipantRepository implements ParticipantRepository {
    private static final String HEADER = "ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType";
    private final Path csvPath;
    private List<Participant> cachedParticipants; // Cache for participants
    private boolean cacheValid = false; // Cache validity flag

    // Default constructor uses default file path
    public CSVParticipantRepository() {
        this.csvPath = Paths.get("database/participants.csv");
        initializeCsv();
    }

    // Constructor with custom file path
    public CSVParticipantRepository(String filePath) {
        this.csvPath = Paths.get(filePath);
        initializeCsv();
    }

    // Initialize CSV file and directories if missing
    private void initializeCsv() {
        try {
            if (csvPath.getParent() != null) {
                Files.createDirectories(csvPath.getParent());
            }

            if (!Files.exists(csvPath)) {
                Files.writeString(csvPath, HEADER + System.lineSeparator());
            }
        } catch (IOException e) {
            throw new RepositoryException(String.format("Failed to initialize data repository: %s", e.getMessage()), e);
        }
    }

    // Parse CSV line to Participant object
    private Participant parseLine(String[] fields) {
        // SQ VAP - 2.1.5.1.4
        return new Participant(fields[0], fields[1], fields[2], fields[3], Integer.parseInt(fields[4]), RoleType.valueOf(fields[5]), Integer.parseInt(fields[6]), PersonalityType.valueOf(fields[7]));
    }

    // Convert Participant to CSV line
    private String participantToCsv(Participant p) {
        return String.join(",", p.getId(), p.getName(), p.getEmail(), p.getGame(), String.valueOf(p.getSkillLevel()), p.getRole().name(), String.valueOf(p.getPersonalityScore()), p.getPersonalityType().name());
    }

    // Read all participants from CSV (with caching)
    private synchronized List<Participant> readAll() {
        if (cacheValid && cachedParticipants != null) {
            return new ArrayList<>(cachedParticipants);
        }

        List<Participant> list = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(csvPath)) {
            String line = br.readLine(); // skip header

            while ((line = br.readLine()) != null) {
                String[] f = line.split(",");
                if (f.length == 8) list.add(parseLine(f)); // SQ VAP - 2.1.5.1.2 & ITF 2.1.7.1.2
            }

        // SQ VAP - 2.1.5.1.5 & ITF 2.1.7.1.5
        } catch (IOException e) {
            throw new RepositoryException(String.format("Failed to read data from repository: %s", e.getMessage()), e);
        }

        cachedParticipants = new ArrayList<>(list);
        cacheValid = true;
        return list;
    }

    // Write all participants to CSV and update cache
    private synchronized void writeAll(List<Participant> participants) {
        try (BufferedWriter bw = Files.newBufferedWriter(csvPath)) {
            bw.write(HEADER);
            bw.newLine();
            for (Participant p : participants) {
                bw.write(participantToCsv(p));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RepositoryException(String.format("Failed to write data to repository: %s", e.getMessage()), e);
        }
        
        // Update cache after write
        cachedParticipants = new ArrayList<>(participants);
        cacheValid = true;
    }

    // Save single participant
    @Override
    public void saveParticipant(Participant participant) {
        List<Participant> list = readAll();
        list.add(participant);
        // SQ RP 2.1.15.1.1
        writeAll(list);
    }

    // Save multiple participants
    @Override
    public void saveAllParticipants(List<Participant> participants) {
        List<Participant> list = readAll();
        list.addAll(participants);
        writeAll(list);
    }

    // Check if participant ID exists
    @Override
    public boolean isParticipantIdExist(String id) {
        // SQ RP 2.1.2.1.1 & 2.1.2.1.2
        return readAll().stream().anyMatch(p -> p.getId().equals(id));
    }

    // Check if participant email exists
    @Override
    public boolean isParticipantEmailExist(String email) {
        // SQ RP 2.1.6.1.1 & 2.1.6.1.2
        return readAll().stream().anyMatch(p -> p.getEmail().equals(email));
    }

    // Get all participant IDs
    @Override
    public Set<String> getAllParticipantIds() {
        Set<String> ids = new HashSet<>();
        for (Participant p : readAll()) ids.add(p.getId());
        return ids;
    }

    // Get all participant emails
    @Override
    public Set<String> getAllParticipantEmails() {
        Set<String> emails = new HashSet<>();
        for (Participant p : readAll()) emails.add(p.getEmail());
        return emails;
    }

    // Find participant by ID
    @Override
    public Optional<Participant> findById(String id) {
        return readAll().stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    // Get all participants
    @Override
    public List<Participant> getAllParticipants() {
        return readAll(); // SQ VAP - 2.1.5.1.1 & 2.1.5.1.6 & ITF 2.1.7.1.1 & 2.1.7.1.1
    }
}
