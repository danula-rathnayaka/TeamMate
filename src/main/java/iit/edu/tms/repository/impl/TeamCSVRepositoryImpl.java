package iit.edu.tms.repository.impl;

import iit.edu.tms.model.Participant;
import iit.edu.tms.model.Team;
import iit.edu.tms.repository.TeamCSVRepository;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TeamCSVRepositoryImpl implements TeamCSVRepository {

    @Override
    public String saveTeams(List<Team> teams, String fileName) throws IOException {
        if (teams == null || teams.isEmpty())
            throw new IllegalArgumentException("Team list is empty. Nothing to save.");

        Path path = Path.of(fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("TeamID,ParticipantID,Name,Email,Role,Game,Personality");
            writer.newLine();

            for (Team team : teams) {
                for (Participant p : team.getMembers()) {
                    writer.write(String.format(
                            "%s,%s,%s,%s,%s,%s,%s,%s,%s",
                            team.getId(),
                            p.getId(),
                            p.getName(),
                            p.getEmail(),
                            p.getGame(),
                            p.getSkillLevel(),
                            p.getRole(),
                            p.getPersonalityScore(),
                            p.getPersonalityType()
                    ));
                    writer.newLine();
                }
            }
        }

        return path.toAbsolutePath().toString();
    }
}
