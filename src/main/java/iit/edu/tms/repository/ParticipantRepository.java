package iit.edu.tms.repository;

import iit.edu.tms.model.Participant;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ParticipantRepository {
    void saveParticipant(Participant participant); // Save a single participant to the repository

    void saveAllParticipants(List<Participant> participants); // Save multiple participants at once

    boolean isParticipantIdExist(String id); // Check if a participant ID already exists

    boolean isParticipantEmailExist(String email); // Check if a participant email already exists

    Set<String> getAllParticipantIds(); // Retrieve all participant IDs

    Set<String> getAllParticipantEmails(); // Retrieve all participant emails

    Optional<Participant> findById(String id); // Find a participant by ID

    List<Participant> getAllParticipants(); // Retrieve all participants
}
