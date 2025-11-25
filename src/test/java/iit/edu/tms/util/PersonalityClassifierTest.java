package iit.edu.tms.util;

import iit.edu.tms.model.PersonalityType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersonalityClassifierTest {

    @Test
    void testClassify_Leader() {
        assertEquals(PersonalityType.LEADER, PersonalityType.classify(95));
        assertEquals(PersonalityType.LEADER, PersonalityType.classify(90));
    }

    @Test
    void testClassify_Balanced() {
        assertEquals(PersonalityType.BALANCED, PersonalityType.classify(89));
        assertEquals(PersonalityType.BALANCED, PersonalityType.classify(70));
    }

    @Test
    void testClassify_Thinker() {
        assertEquals(PersonalityType.THINKER, PersonalityType.classify(69));
        assertEquals(PersonalityType.THINKER, PersonalityType.classify(50));
    }

    @Test
    void testClassify_Observer() {
        assertEquals(PersonalityType.OBSERVER, PersonalityType.classify(49));
        assertEquals(PersonalityType.OBSERVER, PersonalityType.classify(0));
    }

    @Test
    void testClassify_BoundaryValues() {
        // Edge cases
        assertEquals(PersonalityType.LEADER, PersonalityType.classify(90));
        assertEquals(PersonalityType.BALANCED, PersonalityType.classify(70));
        assertEquals(PersonalityType.THINKER, PersonalityType.classify(50));
        assertEquals(PersonalityType.OBSERVER, PersonalityType.classify(0));
    }
}
