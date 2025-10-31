package iit.edu.tms.controller;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.GameType;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;
import iit.edu.tms.service.ParticipantService;
import iit.edu.tms.service.impl.ParticipantServiceImpl;
import iit.edu.tms.util.CLIInputHandler;
import iit.edu.tms.util.LoggerService;
import iit.edu.tms.util.RegexPatterns;
import iit.edu.tms.util.SurveyQuestionLoader;

import java.util.AbstractMap;
import java.util.List;
import java.util.logging.Logger;


public class ParticipantController {
    private static final Logger logger = LoggerService.getLogger(ParticipantController.class);
    private final ParticipantService service = new ParticipantServiceImpl();

    // Main method for running the CLI application
    public static void main(String[] args) {
        ParticipantController controller = new ParticipantController();
        controller.registerParticipant();
    }

    public void registerParticipant() {
        try {
            System.out.println("==== Participant Registration ====");

            String id = CLIInputHandler.promptValidated(
                    "Please enter Participant ID: ",
                    RegexPatterns.PARTICIPANT_ID,
                    "Invalid ID format. Please enter in the format PXXX"
            ).toUpperCase();

            String name = CLIInputHandler.promptValidated(
                    "Please enter Participant Name: ",
                    RegexPatterns.NAME,
                    "Name cannot be empty and must only contain letters and spaces."
            );

            String email = CLIInputHandler.promptValidated(
                    "Please enter Participant Email: ",
                    RegexPatterns.EMAIL,
                    "Invalid email format. Please enter a valid email."
            );

            GameType game = CLIInputHandler.selectEnumType(GameType.class);

            Integer skillLevel = Integer.parseInt(CLIInputHandler.promptValidated(
                    "Please enter Skill Level (1-10): ",
                    RegexPatterns.SKILL_LEVEL,
                    "Invalid Skill Level. Please enter a number between 1 and 10."
            ));

            RoleType role = CLIInputHandler.selectEnumType(RoleType.class);

            System.out.println("Please take this quick survey to find your personality.");

            AbstractMap.SimpleEntry<Integer, PersonalityType> personalityData = service.processSurvey(takePersonalitySurvey(SurveyQuestionLoader.loadQuestions()));

            service.saveParticipant(new Participant(id, name, email, game, skillLevel, role, personalityData.getKey(), personalityData.getValue()));
        } catch (InvalidAttributeException e) {
            System.err.println("\nError: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("\nAn unexpected error occurred. Please try again.");
            logger.severe(e.getMessage());
        }
    }

    private List<Integer> takePersonalitySurvey(List<String> questions) {
        System.out.println("\nPlease rate the following statements from 1 (Strongly Disagree) to 5 (Strongly Agree).");

        List<Integer> scores = new java.util.ArrayList<>();

        for (String question : questions) {
            int score = Integer.parseInt(CLIInputHandler.promptValidated(
                    question + " (1-5): ",
                    "^[1-5]$",
                    "Invalid input. Please enter a number between 1 and 5."
            ));
            scores.add(score);
        }

        return scores;
    }
}
