package iit.edu.tms.repository;

import iit.edu.tms.model.Participant;

public interface ParticipantRepository {
    void saveParticipant(Participant participant);

    boolean isParticipantIdExist(String id);

    boolean isParticipantEmailExist(String email);
}
