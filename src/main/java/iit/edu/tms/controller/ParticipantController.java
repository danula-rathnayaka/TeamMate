package iit.edu.tms.controller;

import iit.edu.tms.exception.InvalidAttributeException;
import iit.edu.tms.model.GameType;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityResult;
import iit.edu.tms.model.RoleType;
import iit.edu.tms.service.ParticipantService;
import iit.edu.tms.util.CLIInputHandler;
import iit.edu.tms.util.LoggerService;
import iit.edu.tms.util.RegexPatterns;
import iit.edu.tms.util.SurveyQuestionLoader;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


public class ParticipantController {
    private static final Logger logger = LoggerService.getLogger(ParticipantController.class);
    private final ParticipantService service;

    public ParticipantController(ParticipantService service) {
        this.service = service;
    }

    public void registerParticipant() {
        try {
            System.out.println("==== Participant Registration ====");

            String id = "";
            while (true) {
                id = CLIInputHandler.promptValidated(
                        "Please enter Participant ID: ",
                        RegexPatterns.PARTICIPANT_ID,
                        "Invalid ID format. Please enter in the format PXXX"
                ).toUpperCase();

                if (service.isParticipantIdExist(id)) {
                    System.err.println("The ID already exists. Please enter a new Participant ID.");
                } else break;
            }

            String name = CLIInputHandler.promptValidated(
                    "Please enter Participant Name: ",
                    RegexPatterns.NAME,
                    "Name cannot be empty and must only contain letters and spaces."
            );

            String email = "";
            while (true) {
                email = CLIInputHandler.promptValidated(
                        "Please enter Participant Email: ",
                        RegexPatterns.EMAIL,
                        "Invalid email format. Please enter a valid email."
                );

                if (service.isParticipantEmailExist(email)) {
                    System.err.println("The email already exists. Please enter a new Participant Email.");
                } else break;
            }

            GameType game = CLIInputHandler.selectEnumType(GameType.class);

            int skillLevel = CLIInputHandler.promptInt("Please enter Skill Level (1-10): ", 1, 10);

            RoleType role = CLIInputHandler.selectEnumType(RoleType.class);

            System.out.println("Please take this quick survey to find your personality.");

            PersonalityResult personalityResult = service.processSurvey(takePersonalitySurvey(SurveyQuestionLoader.loadQuestions()));

            service.saveParticipant(new Participant(id, name, email, game, skillLevel, role, personalityResult.score(), personalityResult.type()));
            logger.log(Level.INFO, "Participant registered: {0}", id);
        } catch (InvalidAttributeException e) {
            System.err.println("\nError: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("\nAn unexpected error occurred. Please try again.");
            logger.log(Level.SEVERE, "Unexpected exception in registerParticipant", e);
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
