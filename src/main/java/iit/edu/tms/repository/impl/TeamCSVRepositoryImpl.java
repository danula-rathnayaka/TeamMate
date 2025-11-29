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

    // Saves the list of teams to a CSV file
    @Override
    public String saveTeams(List<Team> teams, List<Participant> unassigned, String fileName) throws IOException {
        // Ensure there are teams to save
        if (teams == null || teams.isEmpty())
            throw new IllegalArgumentException("Team list is empty. Nothing to save.");

        Path folderPath = Path.of("team_exports");
        if (!Files.exists(folderPath)) {
            Files.createDirectories(folderPath);
        }
        Path path = folderPath.resolve(fileName);

        // Write to CSV file
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("TeamID,ParticipantID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType");
            writer.newLine();

            // Write each team and its members to the CSV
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

            // Write each team and its members to the CSV
            for (Participant p : unassigned) {
                writer.write(String.format(
                        "%s,%s,%s,%s,%s,%s,%s,%s,%s",
                        "Unassigned",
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

        // Return the file path where the teams were saved
        return path.toAbsolutePath().toString();
    }
}
