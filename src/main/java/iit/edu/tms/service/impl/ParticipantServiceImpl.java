package iit.edu.tms.service.impl;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.service.ParticipantService;
import iit.edu.tms.service.result.PersonalityResult;
import iit.edu.tms.util.LoggerService;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ParticipantServiceImpl implements ParticipantService {
    // Logger instance for this service
    private static final Logger logger = LoggerService.getLogger(ParticipantServiceImpl.class);
    // Participant Repository
    private final ParticipantRepository repository;

    // Constructor injection of ParticipantRepository
    public ParticipantServiceImpl(ParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public PersonalityResult processSurvey(List<Integer> responses) throws InvalidAttributeException {

        // Run entire processing in a background thread
        CompletableFuture<PersonalityResult> future = CompletableFuture.supplyAsync(() -> {

            // Ensure survey responses are not null or empty
            // SQ RP 2.1.13.1
            if (responses == null || responses.isEmpty()) {
                throw new CompletionException(new InvalidAttributeException("Survey responses cannot be null or empty."));
            }

            // Ensure all responses are within the valid range (1-5)
            if (responses.stream().anyMatch(r -> r < 1 || r > 5)) {
                throw new CompletionException(new InvalidAttributeException("All survey responses must be between 1 and 5."));
            }

            // Calculate total score
            double total = responses.stream().mapToInt(Integer::intValue).sum();

            // Scale score to a 0-100 range
            double scaledScore = (total / (responses.size() * 5.0)) * 100.0;

            // Classify personality type based on scaled score
            PersonalityType type = PersonalityType.classify(scaledScore);

            logger.log(Level.INFO, String.format("Processed survey: score=%.2f, type=%s", scaledScore, type));

            // Return the result, rounded to nearest integer
            return new PersonalityResult((int) Math.round(scaledScore), type); // SQ RP 2.1.13.2
        });

        try {
            // Wait for the background computation to finish
            return future.join();
        } catch (CompletionException e) {
            // Unwrap InvalidAttributeException and throw it
            if (e.getCause() instanceof InvalidAttributeException iae) {
                throw iae;
            }
            // Rethrow unexpected exceptions
            throw e;
        }
    }

    @Override
    public void saveParticipant(Participant participant) {
        // Save the participant to the repository
        // SQ RP 2.1.15.1
        repository.saveParticipant(participant);
    }

    @Override
    public boolean isParticipantIdExist(String id) {
        // Check if a participant with the given ID already exists
        // SQ RP 2.1.2.1 & 2.1.2.1.3
        return repository.isParticipantIdExist(id);
    }

    @Override
    public boolean isParticipantEmailExist(String email) {
        // Check if a participant with the given email already exists
        // SQ RP 2.1.6.1 & 2.1.2.2
        return repository.isParticipantEmailExist(email);
    }

    @Override
    public List<Participant> getAllParticipants() {
        // Retrieves all participants from the repository.
        // SQ VAP - 2.1.5.1 & 2.1.5.1.7
        return repository.getAllParticipants();
    }
}