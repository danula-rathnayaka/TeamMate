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
    private static final Logger logger = LoggerService.getLogger(ParticipantServiceImpl.class);
    private final ParticipantRepository repository;

    // Constructor injection of ParticipantRepository
    public ParticipantServiceImpl(ParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public PersonalityResult processSurvey(List<Integer> responses) throws InvalidAttributeException {

        // Run entire processing in a background thread
        CompletableFuture<PersonalityResult> future = CompletableFuture.supplyAsync(() -> {

            // === VALIDATION ===
            if (responses == null || responses.isEmpty()) {
                throw new CompletionException(new InvalidAttributeException("Survey responses cannot be null or empty."));
            }

            if (responses.stream().anyMatch(r -> r < 1 || r > 5)) {
                throw new CompletionException(new InvalidAttributeException("All survey responses must be between 1 and 5."));
            }

            double total = responses.stream().mapToInt(Integer::intValue).sum();
            double scaledScore = (total / (responses.size() * 5.0)) * 100.0;

            PersonalityType type = PersonalityType.classify(scaledScore);

            logger.log(Level.INFO, String.format("Processed survey: score=%.2f, type=%s", scaledScore, type));

            // Create result
            return new PersonalityResult((int) Math.round(scaledScore), type);
        });

        try {
            // Wait for background thread
            return future.join();
        } catch (CompletionException e) {
            if (e.getCause() instanceof InvalidAttributeException iae) {
                throw iae;
            }
            throw e;
        }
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

    @Override
    public List<Participant> getAllParticipants() {
        return repository.getAllParticipants();
    }
}