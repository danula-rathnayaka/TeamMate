package iit.edu.tms.service.impl;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.TeamFormationException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;
import iit.edu.tms.model.Team;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.repository.TeamCSVRepository;
import iit.edu.tms.service.result.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TeamServiceImplTest {

    private TeamServiceImpl service;
    private MockParticipantRepository mockParticipantRepo;
    private MockTeamCSVRepository mockTeamRepo;

    @BeforeEach
    public void setUp() {
        mockParticipantRepo = new MockParticipantRepository();
        mockTeamRepo = new MockTeamCSVRepository();
        service = new TeamServiceImpl(mockParticipantRepo, mockTeamRepo);
    }

    @Test
    public void testValidateDatasetEmpty() {
        assertThrows(TeamFormationException.class, () -> service.validateDataset(3));
    }

    @Test
    public void testValidateDatasetValid() throws TeamFormationException {
        // Add 6 participants
        for (int i = 0; i < 6; i++) {
            mockParticipantRepo.participants.add(new Participant("P" + i, "Name" + i, "email" + i, "Game", 5, RoleType.ATTACKER, 50, PersonalityType.BALANCED));
        }

        ValidationResult result = service.validateDataset(3);
        assertEquals(6, result.getTotal());
        assertEquals(2, result.getNumTeams());
        assertEquals(0, result.getLeftover());
    }

    // Mock Repositories
    private static class MockParticipantRepository implements ParticipantRepository {
        List<Participant> participants = new ArrayList<>();

        @Override
        public void saveParticipant(Participant participant) {}
        @Override
        public void saveAllParticipants(List<Participant> participants) {}
        @Override
        public boolean isParticipantIdExist(String id) { return false; }
        @Override
        public boolean isParticipantEmailExist(String email) { return false; }
        @Override
        public Set<String> getAllParticipantIds() { return Collections.emptySet(); }
        @Override
        public Set<String> getAllParticipantEmails() { return Collections.emptySet(); }
        @Override
        public Optional<Participant> findById(String id) { return Optional.empty(); }
        
        @Override
        public List<Participant> getAllParticipants() {
            return participants;
        }
    }

    private static class MockTeamCSVRepository implements TeamCSVRepository {
        @Override
        public String saveTeams(List<Team> teams, List<Participant> unassigned, String filename) throws IOException {
            return "mock/path/" + filename;
        }
    }
}
