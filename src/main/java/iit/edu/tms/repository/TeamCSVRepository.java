package iit.edu.tms.repository;

import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;

import java.io.IOException;
import java.util.List;

public interface TeamCSVRepository {
    String saveTeams(List<Team> teams, List<Participant> unassigned, String fileName) throws IOException;
}
