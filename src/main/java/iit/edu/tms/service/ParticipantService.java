package iit.edu.tms.service;

import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityResult;
import iit.edu.tms.model.PersonalityType;

import java.util.AbstractMap;
import java.util.List;

public interface ParticipantService {
    PersonalityResult processSurvey(List<Integer> integers);

    void saveParticipant(Participant participant);

    boolean isParticipantIdExist(String id);

    boolean isParticipantEmailExist(String email);
}
