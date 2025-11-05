package iit.edu.tms.service.impl;

import iit.edu.tms.exception.TeamFormationError;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;
import iit.edu.tms.model.TeamFormationResult;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.repository.TeamCSVRepository;
import iit.edu.tms.service.TeamService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TeamServiceImpl implements TeamService {
    private final ParticipantRepository participantRepository;
    private final TeamCSVRepository teamCSVRepository;

    // Constructor to inject dependencies for ParticipantRepository and TeamCSVRepository
    public TeamServiceImpl(ParticipantRepository participantRepository, TeamCSVRepository teamCSVRepository) {
        this.participantRepository = participantRepository;
        this.teamCSVRepository = teamCSVRepository;
    }

    @Override
    public TeamFormationResult formTeams(Integer teamSize) throws TeamFormationError {
        // Validate that the team size is greater than zero
        if (teamSize == null || teamSize <= 0)
            throw new TeamFormationError("Team size must be greater than zero.");

        // Fetch the list of all participants from the repository
        List<Participant> participants = participantRepository.getAllParticipants();

        // Check if there are participants available for team formation
        if (participants.isEmpty())
            throw new TeamFormationError("No participants available for team formation.");

        // Generate the teams based on the participants and team size
        List<Team> teams = generateTeamsSkeleton(participants, teamSize);

        try {
            // Save the formed teams to a CSV file and return the file path
            String filePath = teamCSVRepository.saveTeams(teams, "formed_teams_" + UUID.randomUUID() + ".csv");

            // Return the result containing the number of teams and the file path of the saved CSV
            return new TeamFormationResult(teams.size(), filePath);
        } catch (Exception e) {
            // If an error occurs while saving the teams to CSV, throw a TeamFormationError
            throw new TeamFormationError("Could not save teams to CSV file.", e);
        }
    }

    private List<Team> generateTeamsSkeleton(List<Participant> participants, int teamSize) {
        // TODO
        List<Team> teams = new ArrayList<>();
        teams.add(new Team("Team-1", participants));
        return teams;
    }
}
