package iit.edu.tms.service.impl;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityResult;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.service.ParticipantService;
import iit.edu.tms.util.LoggerService;
import iit.edu.tms.util.PersonalityClassifier;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ParticipantServiceImpl implements ParticipantService {
    private static final Logger logger = LoggerService.getLogger(ParticipantServiceImpl.class);
    private final ParticipantRepository repository;

    // Constructor injection of ParticipantRepository
    public ParticipantServiceImpl(ParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public PersonalityResult processSurvey(List<Integer> responses) throws InvalidAttributeException {
        // Check if the survey responses list is null or empty or  outside the expected range
        if (responses == null || responses.isEmpty()) {
            throw new InvalidAttributeException("Survey responses cannot be null or empty.");
        }

        if (responses.stream().anyMatch(r -> r < 1 || r > 5)) {
            throw new InvalidAttributeException("Responses must be between 1 and 5.");
        }

        // Calculate the total sum of responses and scaled score as a percentage
        double total = responses.stream().mapToInt(Integer::intValue).sum();
        double scaledScore = (total / (responses.size() * 5.0)) * 100.0;

        // Classify the personality type based on the scaled score
        PersonalityType type = PersonalityClassifier.classify(scaledScore);

        logger.log(
                Level.INFO,
                "Processed survey: score=%f, type=%s".formatted(scaledScore, type)
        );

        // Return a PersonalityResult with the rounded score and the determined personality type
        return new PersonalityResult((int) Math.round(scaledScore), type);
    }

    @Override
    public void saveParticipant(Participant participant) {
        // Save the participant to the repository
        repository.saveParticipant(participant);
    }

    @Override
    public boolean isParticipantIdExist(String id) {
        // Check if a participant with the given ID already exists
        return repository.isParticipantIdExist(id);
    }

    @Override
    public boolean isParticipantEmailExist(String email) {
        // Check if a participant with the given email already exists
        return repository.isParticipantEmailExist(email);
    }
}