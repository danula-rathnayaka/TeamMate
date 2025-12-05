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

    // Save teams and unassigned participants to a CSV file
    @Override
    public String saveTeams(List<Team> teams, List<Participant> unassigned, String fileName) throws IOException {
        // Ensure there are teams to save
        if (teams == null || teams.isEmpty())
            throw new IllegalArgumentException("Team list is empty. Nothing to save.");

        // Create export folder if missing
        Path folderPath = Path.of("team_exports");
        if (!Files.exists(folderPath)) {
            Files.createDirectories(folderPath);
        }
        Path path = folderPath.resolve(fileName);

        // Write teams and unassigned participants to CSV
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            // Write CSV header
            writer.write("TeamID,ParticipantID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType");
            writer.newLine();

            // Write each team and its members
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
