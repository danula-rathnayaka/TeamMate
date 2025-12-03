package iit.edu.tms.repository;

import iit.edu.tms.model.GameType;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;
import iit.edu.tms.repository.impl.CSVParticipantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryParticipantRepositoryTest {

    private CSVParticipantRepository repository;

    @BeforeEach
    void setUp() {
        repository = new CSVParticipantRepository("database/participants.csv");
    }

    @Test
    void testSaveParticipantAndExists() {
        Participant p = new Participant("P001", "Danula", "danula@test.com", GameType.CHESS, 5, RoleType.STRATEGIST, 75, PersonalityType.BALANCED);
        repository.saveParticipant(p);

        assertTrue(repository.isParticipantIdExist("P001"));
        assertTrue(repository.isParticipantEmailExist("danula@test.com"));
        assertFalse(repository.isParticipantIdExist("P999"));
        assertFalse(repository.isParticipantEmailExist("unknown@test.com"));
    }
}
