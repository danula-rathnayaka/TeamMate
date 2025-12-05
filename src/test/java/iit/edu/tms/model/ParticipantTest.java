package iit.edu.tms.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ParticipantTest {

    @Test
    public void testParticipantConstructorAndGetters() {
        Participant p = new Participant("P001", "John Doe", "john@example.com", "Valorant", 5, RoleType.ATTACKER, 85, PersonalityType.BALANCED);

        assertEquals("P001", p.getId());
        assertEquals("John Doe", p.getName());
        assertEquals("john@example.com", p.getEmail());
        assertEquals("Valorant", p.getGame());
        assertEquals(5, p.getSkillLevel());
        assertEquals(RoleType.ATTACKER, p.getRole());
        assertEquals(85, p.getPersonalityScore());
        assertEquals(PersonalityType.BALANCED, p.getPersonalityType());
    }

    @Test
    public void testToString() {
        Participant p = new Participant("P002", "Jane Doe", "jane@example.com", "Dota", 8, RoleType.SUPPORTER, 92, PersonalityType.LEADER);
        String str = p.toString();
        
        assertTrue(str.contains("P002"));
        assertTrue(str.contains("Jane Doe"));
        assertTrue(str.contains("LEADER"));
    }
}
