package iit.edu.tms.repository;

import iit.edu.tms.model.Participant;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ParticipantRepository {
    void saveParticipant(Participant participant);

    void saveAllParticipants(List<Participant> participants);

    boolean isParticipantIdExist(String id);

    boolean isParticipantEmailExist(String email);

    Set<String> getAllParticipantIds();

    Set<String> getAllParticipantEmails();

    Optional<Participant> findById(String p005);

    List<Participant> getAllParticipants();
}
