package iit.edu.tms.controller;

import iit.edu.tms.exception.TeamFormationError;
import iit.edu.tms.model.TeamFormationResult;
import iit.edu.tms.service.TeamService;
import iit.edu.tms.util.CLIInputHandler;
import iit.edu.tms.util.LoggerService;

import java.util.logging.Level;
import java.util.logging.Logger;

public class TeamController {
    private static final Logger logger = LoggerService.getLogger(TeamController.class);
    private final TeamService service;

    // Constructor to inject the TeamService dependency
    public TeamController(TeamService service) {
        this.service = service;
    }

    // Method to prompt user for the team size
    public void formTeams() {
        System.out.println("=== Participant Team Formation ===");

        // Prompt user to input the team size, ensuring the input is valid (positive integer)
        String teamSizeInput = CLIInputHandler.promptValidated(
                "Please enter the team size (minimum 1): ",
                "^[1-9]\\d*$",  // Regex to validate positive integer input
                "Invalid input. Please enter a positive number greater than 0."
        );

        // Convert the team size input to an integer
        int teamSize = Integer.parseInt(teamSizeInput);

        // Call method to handle team formation process
        handleTeamFormation(teamSize);
    }

    // Method to handle the team formation logic
    private void handleTeamFormation(Integer teamSize) {
        try {
            // Call the service to form teams and get the result
            TeamFormationResult result = service.formTeams(teamSize);

            // Output the result of the team formation
            System.out.println("Team formation success. Formed " + result.numOfTeams() + " teams.");
            System.out.println("Team details file saved at " + result.filePath());

            // Log the successful team formation
            logger.info("Team formation completed successfully. Saved at: " + result.filePath());
        } catch (TeamFormationError e) {
            // If Team Formation fails, handle the exception
            System.out.println("\nTeam formation failed: " + e.getMessage());
            logger.info("Team formation failed: " + e.getMessage());
        } catch (Exception e) {
            // Catch-all for any unexpected runtime errors and prevents the program from crashing in worst-case scenario
            logger.log(Level.SEVERE, "An unexpected error occurred. Please try again.", e);
        }
    }
}
