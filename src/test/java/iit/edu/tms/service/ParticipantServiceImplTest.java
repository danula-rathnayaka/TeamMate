package iit.edu.tms.service;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.*;
import iit.edu.tms.repository.impl.InMemoryParticipantRepository;
import iit.edu.tms.service.impl.ParticipantServiceImpl;
import iit.edu.tms.service.result.PersonalityResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParticipantServiceImplTest {

    private ParticipantServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ParticipantServiceImpl(new InMemoryParticipantRepository());
    }

    @Test
    void testProcessSurvey_Leader() {
        PersonalityResult result = service.processSurvey(Arrays.asList(5, 5, 5, 5, 5));
        assertEquals(PersonalityType.LEADER, result.type());
        assertEquals(100, result.score());
    }

    @Test
    void testProcessSurvey_Observer() {
        PersonalityResult result = service.processSurvey(Arrays.asList(1, 1, 1, 1, 1));
        assertEquals(PersonalityType.OBSERVER, result.type());
    }

    @Test
    void testProcessSurvey_EmptyList() {
        Exception exception = assertThrows(InvalidAttributeException.class, () ->
                service.processSurvey(List.of())
        );
        assertEquals("Survey responses cannot be null or empty.", exception.getMessage());
    }

    @Test
    void testSaveAndCheckParticipant() {
        Participant p = new Participant("P001", "Danula", "danula@test.com", GameType.CHESS, 5, RoleType.STRATEGIST, 80, PersonalityType.BALANCED);
        service.saveParticipant(p);
        assertTrue(service.isParticipantIdExist("P001"));
        assertTrue(service.isParticipantEmailExist("danula@test.com"));
        assertFalse(service.isParticipantIdExist("P999"));
    }
}
