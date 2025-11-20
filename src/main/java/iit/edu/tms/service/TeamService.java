package iit.edu.tms.service;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.TeamFormationError;
import iit.edu.tms.model.FormationOptions;
import iit.edu.tms.model.Team;
import iit.edu.tms.model.TeamFormationResult;
import iit.edu.tms.model.ValidationReport;

import java.util.List;

public interface TeamService {
    TeamFormationResult formTeams(Integer teamSize, ValidationReport report, FormationOptions opts, int maxSameGamePerTeam, OrganizerSession session) throws TeamFormationError;

    ValidationReport validateDataset(int teamSize) throws TeamFormationError;

    FormationOptions askUserForFormationOptions(ValidationReport report);

    int computeGameCap(ValidationReport report, int teamSize, FormationOptions opts);

    List<Team> optimizeTeamSkillBalance(
            List<Team> teams,
            int teamSize,
            int maxSameGamePerTeam,
            int maxIter,
            double targetGap,
            int K
    );

    String saveTeamsToCSV(List<Team> teams, String s) throws TeamFormationError;
}
