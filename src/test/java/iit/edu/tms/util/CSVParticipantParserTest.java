package iit.edu.tms.util;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CSVParticipantParserTest {

    @Test
    public void testParseValidLine() throws CSVImportException {
        String[] cols = {"P100", "Alice", "alice@university.edu", "Chess", "7", "Strategist", "60", "THINKER"};
        Participant p = CSVParticipantParser.parse(cols, 1);

        assertNotNull(p);
        assertEquals("P100", p.getId());
        assertEquals("Alice", p.getName());
        assertEquals(RoleType.STRATEGIST, p.getRole());
        assertEquals(PersonalityType.THINKER, p.getPersonalityType());
    }

    @Test
    public void testParseInsufficientColumns() {
        String[] cols = {"P101", "Bob"};
        assertThrows(CSVImportException.class, () -> CSVParticipantParser.parse(cols, 2));
    }

    @Test
    public void testParseInvalidEmail() {
        String[] cols = {"P102", "Charlie", "invalid-email", "Game", "5", "Supporter", "50", "THINKER"};
        assertThrows(CSVImportException.class, () -> CSVParticipantParser.parse(cols, 3));
    }

    @Test
    public void testParseInvalidNumber() {
        String[] cols = {"P103", "Dave", "dave@university.edu", "Game", "NotANumber", "Supporter", "50", "THINKER"};
        assertThrows(CSVImportException.class, () -> CSVParticipantParser.parse(cols, 4));
    }
}
