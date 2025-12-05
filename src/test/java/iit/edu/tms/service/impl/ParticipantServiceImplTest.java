package iit.edu.tms.service.impl;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.service.result.PersonalityResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ParticipantServiceImplTest {

    private ParticipantServiceImpl service;
    private MockParticipantRepository mockRepo;

    @BeforeEach
    public void setUp() {
        mockRepo = new MockParticipantRepository();
        service = new ParticipantServiceImpl(mockRepo);
    }

    @Test
    public void testProcessSurveyValid() throws InvalidAttributeException {
        List<Integer> responses = Arrays.asList(5, 5, 5, 5, 5); // Total 25 -> 100% -> LEADER
        PersonalityResult result = service.processSurvey(responses);

        assertNotNull(result);
        assertEquals(100, result.score());
        assertEquals(PersonalityType.LEADER, result.type());
    }

    @Test
    public void testProcessSurveyInvalidRange() {
        List<Integer> responses = Arrays.asList(6, 1, 1, 1, 1);
        assertThrows(InvalidAttributeException.class, () -> service.processSurvey(responses));
    }

    @Test
    public void testProcessSurveyNull() {
        assertThrows(InvalidAttributeException.class, () -> service.processSurvey(null));
    }

    @Test
    public void testSaveParticipant() {
        Participant p = new Participant("P999", "Test", "test@test.com", "Game", 5, null, 50, PersonalityType.BALANCED);
        service.saveParticipant(p);
        assertTrue(mockRepo.savedParticipants.contains(p));
    }

    @Test
    public void testIsParticipantIdExist() {
        mockRepo.existingIds.add("P123");
        assertTrue(service.isParticipantIdExist("P123"));
        assertFalse(service.isParticipantIdExist("P999"));
    }

    // Simple Mock Repository
    private static class MockParticipantRepository implements ParticipantRepository {
        List<Participant> savedParticipants = new ArrayList<>();
        Set<String> existingIds = new HashSet<>();
        Set<String> existingEmails = new HashSet<>();

        @Override
        public void saveParticipant(Participant participant) {
            savedParticipants.add(participant);
        }

        @Override
        public void saveAllParticipants(List<Participant> participants) {
            savedParticipants.addAll(participants);
        }

        @Override
        public boolean isParticipantIdExist(String id) {
            return existingIds.contains(id);
        }

        @Override
        public boolean isParticipantEmailExist(String email) {
            return existingEmails.contains(email);
        }

        @Override
        public Set<String> getAllParticipantIds() {
            return existingIds;
        }

        @Override
        public Set<String> getAllParticipantEmails() {
            return existingEmails;
        }

        @Override
        public Optional<Participant> findById(String id) {
            return Optional.empty();
        }

        @Override
        public List<Participant> getAllParticipants() {
            return new ArrayList<>(savedParticipants);
        }
    }
}
