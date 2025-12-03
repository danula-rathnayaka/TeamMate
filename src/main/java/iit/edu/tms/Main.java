package iit.edu.tms;

import iit.edu.tms.controller.CSVController;
import iit.edu.tms.controller.ParticipantController;
import iit.edu.tms.controller.TeamController;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.repository.TeamCSVRepository;
import iit.edu.tms.repository.impl.CSVParticipantRepository;
import iit.edu.tms.repository.impl.TeamCSVRepositoryImpl;
import iit.edu.tms.service.CSVService;
import iit.edu.tms.service.ParticipantService;
import iit.edu.tms.service.TeamService;
import iit.edu.tms.service.impl.CSVServiceImpl;
import iit.edu.tms.service.impl.ParticipantServiceImpl;
import iit.edu.tms.service.impl.TeamServiceImpl;
import iit.edu.tms.util.CLIInputHandler;

public class Main {
    public static void main(String[] args) {
        ParticipantRepository participantRepository = new CSVParticipantRepository("database/participants.csv");
        TeamCSVRepository teamCSVRepository = new TeamCSVRepositoryImpl();

        CSVService csvService = new CSVServiceImpl(participantRepository);
        ParticipantService participantService = new ParticipantServiceImpl(participantRepository);
        TeamService teamService = new TeamServiceImpl(participantRepository, teamCSVRepository);

        CSVController csvController = new CSVController(csvService);
        ParticipantController participantController = new ParticipantController(participantService);
        TeamController teamController = new TeamController(teamService);

        while (true) {
            System.out.println("\n==== Team Management System ====");
            System.out.println("1. Import Participants from CSV");
            System.out.println("2. Register Participant Manually");
            System.out.println("3. Form Teams");
            System.out.println("4. Exit");

            String choice = CLIInputHandler.getValidatedInput(
                    "Please select an option (1-4): ",
                    "^[1-4]$",
                    "Invalid choice. Enter 1, 2, 3, or 4."
            );

            switch (choice) {
                case "1" -> csvController.importFromCSV();
                case "2" -> participantController.registerParticipant();
                case "3" -> teamController.formTeams();
                case "4" -> {
                    System.out.println("Exiting... Goodbye!");
                    return;
                }
                default -> System.err.println("Unexpected choice. Try again.");
            }
        }
    }
}
