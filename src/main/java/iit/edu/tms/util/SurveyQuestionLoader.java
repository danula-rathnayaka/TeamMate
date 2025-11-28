package iit.edu.tms.util;

import iit.edu.tms.exception.SurveyLoadingException;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SurveyQuestionLoader {

    private static final Logger logger = LoggerService.getLogger(SurveyQuestionLoader.class);

    // Holds the async loaded questions
    private static final CompletableFuture<List<String>> questionsFuture;

    static {
        // Load questions asynchronously when the class is first loaded
        questionsFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return loadQuestionsSync();
            } catch (SurveyLoadingException e) {
                logger.log(Level.SEVERE, "Failed to load survey questions asynchronously", e);
                return List.of();  // fallback empty list
            }
        });
    }

    // Prevent instantiation
    private SurveyQuestionLoader() {
    }

    /**
     * Public method accessed by the controller.
     * Waits only if async loading is not done yet.
     */
    public static List<String> getQuestions() throws SurveyLoadingException {
        try {
            List<String> result = questionsFuture.get();
            if (result.isEmpty()) {
                throw new SurveyLoadingException("Survey questions could not be loaded.");
            }
            return result;
        } catch (Exception e) {
            throw new SurveyLoadingException("Failed to retrieve survey questions.", e);
        }
    }

    private static List<String> loadQuestionsSync() throws SurveyLoadingException {
        List<String> questions = new ArrayList<>();

        try (InputStream inputStream = SurveyQuestionLoader.class
                .getClassLoader()
                .getResourceAsStream("survey_questions.yaml")) {

            if (inputStream == null) {
                throw new SurveyLoadingException("Survey YAML file not found!");
            }

            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(inputStream);

            if (data == null || data.isEmpty()) {
                throw new SurveyLoadingException("Empty or invalid YAML content.");
            }

            Object listObj = data.get("personalitySurvey");

            if (!(listObj instanceof List<?> list)) {
                throw new SurveyLoadingException("Invalid YAML structure: personalitySurvey must be a list.");
            }

            for (Object obj : list) {
                if (obj instanceof String) {
                    questions.add((String) obj);
                }
            }

            if (questions.isEmpty()) {
                throw new SurveyLoadingException("No valid survey questions found.");
            }

            logger.info("Loaded " + questions.size() + " survey questions asynchronously.");
            return questions;

        } catch (SurveyLoadingException e) {
            throw e;
        } catch (Exception e) {
            throw new SurveyLoadingException("Unexpected error while loading survey questions.", e);
        }
    }
}