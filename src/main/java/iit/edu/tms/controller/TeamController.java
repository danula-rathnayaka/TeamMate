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

    public TeamController(TeamService service) {
        this.service = service;
    }

    public void formTeams() {
        System.out.println("=== Participant Team Formation ===");

        String teamSizeInput = CLIInputHandler.promptValidated(
                "Please enter the team size (minimum 1): ",
                "^[1-9]\\d*$",
                "Invalid input. Please enter a positive number greater than 0."
        );

        int teamSize = Integer.parseInt(teamSizeInput);

        try {
            TeamFormationResult result = service.formTeams(teamSize);
            System.out.println("Team formation success. Formed " + result.numOfTeams() + " teams.");
            System.out.println("Team details file saved at " + result.filePath());
            logger.info("Team formation completed successfully.");
        } catch (TeamFormationError e) {
            System.err.println("\nTeam formation failed: " + e.getMessage());
            logger.log(Level.SEVERE, "Error during team formation", e);
        }
    }
}
