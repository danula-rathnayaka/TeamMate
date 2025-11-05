package iit.edu.tms.repository.impl;

import iit.edu.tms.model.Participant;
import iit.edu.tms.repository.ParticipantRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public class InMemoryParticipantRepository implements ParticipantRepository {
    private static final Logger logger = Logger.getLogger(InMemoryParticipantRepository.class.getName());

    // Thread-safe maps to store participants by ID and email
    private final ConcurrentMap<String, Participant> participantsById = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Participant> participantsByEmail = new ConcurrentHashMap<>();

    // Synchronized list to maintain insertion order
    private final List<Participant> participantList = Collections.synchronizedList(new ArrayList<>());

    // Save the participant by ID, email, and in the participant list
    @Override
    public void saveParticipant(Participant participant) {
        participantsById.put(participant.getId(), participant);
        participantsByEmail.put(participant.getEmail(), participant);
        participantList.add(participant);
        logger.log(Level.INFO, "Participant saved: ID = {0}, Email = {1}", new Object[]{participant.getId(), participant.getEmail()});
    }

    // Save a list of participants by ID, email, and in the participant list
    @Override
    public void saveAllParticipants(List<Participant> participants) {
        synchronized (participantList) {
            for (Participant p : participants) {
                participantsById.put(p.getId(), p);
                participantsByEmail.put(p.getEmail(), p);
                participantList.add(p);
            }
        }
        logger.log(Level.INFO, "Batch of {0} participants saved", participants.size());
    }

    // Check if a participant with the given ID exists
    @Override
    public boolean isParticipantIdExist(String id) {
        boolean exists = participantsById.containsKey(id);
        logger.log(Level.INFO, "Checked participant ID existence: ID = {0}, Exists = {1}", new Object[]{id, exists});
        return exists;
    }

    // Check if a participant with the given email exists
    @Override
    public boolean isParticipantEmailExist(String email) {
        boolean exists = participantsByEmail.containsKey(email);
        logger.log(Level.INFO, "Checked participant email existence: Email = {0}, Exists = {1}", new Object[]{email, exists});
        return exists;
    }

    // Return all participant IDs
    @Override
    public Set<String> getAllParticipantIds() {
        logger.log(Level.INFO, "Fetched all participant IDs");
        return participantsById.keySet();
    }

    // Return all participant emails
    @Override
    public Set<String> getAllParticipantEmails() {
        logger.log(Level.INFO, "Fetched all participant emails");
        return participantsByEmail.keySet();
    }

    // Find a participant by their ID
    @Override
    public Optional<Participant> findById(String id) {
        Optional<Participant> participant = Optional.ofNullable(participantsById.get(id));
        if (participant.isPresent()) {
            logger.log(Level.INFO, "Participant found by ID: ID = {0}", id);
        } else {
            logger.log(Level.INFO, "Participant not found by ID: ID = {0}", id);
        }
        return participant;
    }

    // Get a copy of all participants
    public List<Participant> getAllParticipants() {
        synchronized (participantList) {
            logger.log(Level.INFO, "Fetched all participants");
            return new ArrayList<>(participantList);
        }
    }
}
