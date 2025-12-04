package iit.edu.tms.service;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.service.result.PersonalityResult;

import java.util.List;

public interface ParticipantService {
    PersonalityResult processSurvey(List<Integer> integers) throws InvalidAttributeException;

    void saveParticipant(Participant participant);

    boolean isParticipantIdExist(String id);

    boolean isParticipantEmailExist(String email);

    List<Participant> getAllParticipants();
}
