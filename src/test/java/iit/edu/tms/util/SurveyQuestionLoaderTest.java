package iit.edu.tms.util;

import iit.edu.tms.exception.SurveyLoadingException;
import org.junit.jupiter.api.*;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

class SurveyQuestionLoaderTest {

    @Test
    void testLoadQuestions_Success() throws SurveyLoadingException {
        List<String> questions = SurveyQuestionLoader.getQuestions();

        assertNotNull(questions, "Questions list should not be null");
        assertEquals(5, questions.size(), "YAML should contain 5 survey questions");
    }

    @Test
    void testLoadQuestions_CachedResult() throws SurveyLoadingException {
        List<String> q1 = SurveyQuestionLoader.getQuestions();
        List<String> q2 = SurveyQuestionLoader.getQuestions();

        assertSame(q1, q2, "Survey questions must be returned from cached future, not reloaded");
    }

    @Test
    void testAsyncLoadingCompletes() throws Exception {
        // Access the private future using reflection
        Field f = SurveyQuestionLoader.class.getDeclaredField("questionsFuture");
        f.setAccessible(true);
        CompletableFuture<?> future = (CompletableFuture<?>) f.get(null);

        assertTrue(future.isDone(), "Async loading should be completed by the time getQuestions() is called");
    }

    @Test
    void testYamlFileExists() {
        var stream = SurveyQuestionLoader.class
                .getClassLoader()
                .getResourceAsStream("survey_questions.yaml");

        assertNotNull(stream, "survey_questions.yaml must exist in classpath resources");
    }

    @Test
    void testLoadedQuestionContent() throws SurveyLoadingException {
        List<String> questions = SurveyQuestionLoader.getQuestions();

        assertFalse(questions.isEmpty(), "Questions must not be empty");
        assertTrue(questions.stream().allMatch(s -> s instanceof String && !s.trim().isEmpty()),
                "All entries must be non-empty strings");
    }
}
