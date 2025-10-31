package iit.edu.tms.service;

import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;

import java.util.AbstractMap;
import java.util.List;

public interface ParticipantService {
    AbstractMap.SimpleEntry<Integer, PersonalityType> processSurvey(List<Integer> integers);

    void saveParticipant(Participant participant);
}
