package iit.edu.tms.util;

import iit.edu.tms.exception.ConfigurationException;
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
            } catch (ConfigurationException e) {
                logger.log(Level.SEVERE, "Failed to load survey questions asynchronously", e);
                return List.of();  // fallback empty list
            }
        });
    }

    // Prevent instantiation
    private SurveyQuestionLoader() {
    }

    public static List<String> getQuestions() throws ConfigurationException {
        try {
            List<String> result = questionsFuture.get(); // SQ RP 2.1.12.1
            if (result.isEmpty()) {
                throw new ConfigurationException("Survey questions could not be loaded from configuration.");
            }
            return result;
        } catch (Exception e) {
            throw new ConfigurationException("Failed to retrieve survey questions.", e);
        }
    }

    private static List<String> loadQuestionsSync() throws ConfigurationException {
        List<String> questions = new ArrayList<>();

        try (InputStream inputStream = SurveyQuestionLoader.class
                .getClassLoader()
                .getResourceAsStream("survey_questions.yaml")) {

            if (inputStream == null) {
                throw new ConfigurationException("Survey configuration file 'survey_questions.yaml' not found. Please ensure the file exists.");
            }

            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(inputStream);

            if (data == null || data.isEmpty()) {
                throw new ConfigurationException("Empty or invalid YAML content in survey configuration.");
            }

            Object listObj = data.get("personalitySurvey");

            if (!(listObj instanceof List<?> list)) {
                throw new ConfigurationException("Invalid YAML structure: personalitySurvey must be a list of questions.");
            }

            for (Object obj : list) {
                if (obj instanceof String) {
                    questions.add((String) obj);
                }
            }

            if (questions.isEmpty()) {
                throw new ConfigurationException("No valid survey questions found in configuration.");
            }

            logger.info("Loaded " + questions.size() + " survey questions asynchronously.");
            return questions;

        } catch (ConfigurationException e) {
            throw e;
        } catch (Exception e) {
            throw new ConfigurationException("Unexpected error while loading survey questions.", e);
        }
    }
}