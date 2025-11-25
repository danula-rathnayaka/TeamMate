package iit.edu.tms.service.result;

import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;

import java.util.List;

public record TeamFormationResult(List<Team> teams, List<Participant> remainderList) {
}
