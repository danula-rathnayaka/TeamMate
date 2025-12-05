package iit.edu.tms.service;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.service.result.PersonalityResult;

import java.util.List;

public interface ParticipantService {
    PersonalityResult processSurvey(List<Integer> integers) throws InvalidAttributeException; // Process survey results

    void saveParticipant(Participant participant); // Save participant data

    boolean isParticipantIdExist(String id); // Check if participant ID already exists

    boolean isParticipantEmailExist(String email); // Check if participant email already exists

    List<Participant> getAllParticipants(); // Get all the participants in the system
}
