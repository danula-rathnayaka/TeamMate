package iit.edu.tms.service;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.model.GameType;
import iit.edu.tms.model.Participant;
import iit.edu.tms.model.PersonalityType;
import iit.edu.tms.model.RoleType;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.repository.impl.InMemoryParticipantRepository;
import iit.edu.tms.service.impl.CSVServiceImpl;
import iit.edu.tms.service.result.CSVImportResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CSVServiceImplTest {

    private Path tempDir;
    private ParticipantRepository repository;
    private CSVServiceImpl service;

    @BeforeEach
    void setUp() throws IOException {
        repository = new InMemoryParticipantRepository();
        service = new CSVServiceImpl(repository);
        tempDir = Files.createTempDirectory("csv_tests_");
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.walk(tempDir)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(p -> p.toFile().delete());
    }

    private Path createTempCSV(String name, String content) throws IOException {
        Path p = tempDir.resolve(name);
        Files.writeString(p, content);
        return p;
    }

    @Test
    void import_success() throws Exception {
        String content = """
                ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType
                P0001,Participant_1,user1@university.edu,Chess,2,Strategist,95,Leader
                P002,Participant_2,user2@university.edu,FIFA,5,Attacker,80,Balanced
                """;
        Path csv = createTempCSV("ok.csv", content);
        CSVImportResult r = service.importParticipantsFromCSV(csv.toString());

        assertEquals(2, r.successParticipants().size());
        assertTrue(repository.isParticipantIdExist("P0001"));
        assertTrue(repository.isParticipantIdExist("P002"));
        assertTrue(r.errorIds().isEmpty());
        assertTrue(r.duplicateIds().isEmpty());
    }

    @Test
    void import_duplicates_detected() throws Exception {
        repository.saveParticipant(new Participant("P0001", "Old", "user1@university.edu",
                GameType.CHESS, 2, RoleType.STRATEGIST, 95, PersonalityType.LEADER));

        String content = """
                ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType
                P0001,Participant_1,user1@university.edu,Chess,2,Strategist,95,Leader
                P002,Participant_2,user2@university.edu,FIFA,5,Attacker,80,Balanced
                """;

        Path csv = createTempCSV("dup.csv", content);
        CSVImportResult r = service.importParticipantsFromCSV(csv.toString());

        assertEquals(1, r.successParticipants().size());
        assertEquals(1, r.duplicateIds().size());
        assertEquals(1, r.duplicateEmails().size());
        assertEquals("P0001", r.duplicateIds().getFirst());
    }

    @Test
    void import_invalid_lines() throws Exception {
        String content = """
                ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType
                P003,Bad,userNoAtEmail,FIFA,5,Attacker,70,Leader
                P004,Invalid,user4@university.edu,Basketball,abc,Supporter,91,Leader
                """;

        Path csv = createTempCSV("invalid.csv", content);
        CSVImportResult r = service.importParticipantsFromCSV(csv.toString());

        assertTrue(r.successParticipants().isEmpty());
        assertEquals(2, r.errorIds().size());
        assertTrue(r.duplicateIds().isEmpty());
    }

    @Test
    void import_file_not_found() {
        assertThrows(CSVImportException.class, () ->
                service.importParticipantsFromCSV("no_file.csv"));
    }

    @Test
    void import_skill_score_boundaries() throws Exception {
        String content = """
                ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType
                P005,Participant_5,user5@university.edu,CS:GO,9,Coordinator,82,Balanced
                P006,Participant_6,user6@university.edu,Valorant,1,Attacker,10,Leader
                """;

        Path csv = createTempCSV("bounds.csv", content);
        CSVImportResult r = service.importParticipantsFromCSV(csv.toString());

        assertEquals(2, r.successParticipants().size());

        Optional<Participant> p = repository.findById("P005");
        assertTrue(p.isPresent());
        assertEquals(9, p.get().getSkillLevel());
        assertEquals(82, p.get().getPersonalityScore());
    }

    @Test
    void import_empty_file() throws IOException {
        Path csv = createTempCSV("empty.csv", "");
        assertThrows(CSVImportException.class, () ->
                service.importParticipantsFromCSV(csv.toString()));
    }

    @Test
    void import_header_only() throws IOException {
        Path csv = createTempCSV("header.csv",
                "ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType");

        assertThrows(CSVImportException.class, () ->
                service.importParticipantsFromCSV(csv.toString()));
    }

    @Test
    void import_quoted_whitespace() throws Exception {
        String content = """
                ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType
                " P010 "," Participant_10 "," user10@uni.edu "," Chess "," 8 "," Strategist "," 90 "," Leader "
                """;

        Path csv = createTempCSV("quoted.csv", content);
        CSVImportResult r = service.importParticipantsFromCSV(csv.toString());

        assertEquals(1, r.successParticipants().size());
        assertTrue(repository.isParticipantIdExist("P010"));
        assertTrue(r.errorIds().isEmpty());
    }

    @Test
    void import_mixed_valid_invalid() throws Exception {
        String content = """
                ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType
                P011,Participant_11,p11@uni.edu,Chess,7,Strategist,85,Leader
                P012,Participant_12,wrongEmail,FIFA,8,Attacker,95,Thinker
                """;

        Path csv = createTempCSV("mixed.csv", content);
        CSVImportResult r = service.importParticipantsFromCSV(csv.toString());

        assertEquals(1, r.successParticipants().size());
        assertEquals(1, r.errorIds().size());
    }

    @Test
    void reimport_detects_duplicates() throws Exception {
        String content = """
                ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType
                P020,Participant_20,user20@uni.edu,Chess,8,Strategist,88,Leader
                """;

        Path csv = createTempCSV("dup2.csv", content);

        CSVImportResult first = service.importParticipantsFromCSV(csv.toString());
        CSVImportResult second = service.importParticipantsFromCSV(csv.toString());

        assertEquals(1, first.successParticipants().size());
        assertTrue(second.successParticipants().isEmpty());
        assertEquals(1, second.duplicateIds().size());
        assertEquals("P020", second.duplicateIds().getFirst());
    }

    @Test
    void concurrency_stress_test() throws Exception {
        StringBuilder b = new StringBuilder();
        b.append("ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType\n");

        for (int i = 1; i <= 200; i++) {
            b.append("P").append(String.format("%03d", i))
                    .append(",A,A").append(i).append("@u.com,Chess,3,Strategist,70,Leader\n");
        }

        Path csv = createTempCSV("stress.csv", b.toString());
        CSVImportResult r = service.importParticipantsFromCSV(csv.toString());

        System.out.println(r);
        assertEquals(200, r.successParticipants().size());
        assertEquals(200, repository.getAllParticipantIds().size());
    }

    @Test
    void malformed_encoding_throws_exception() throws Exception {
        Path csv = tempDir.resolve("bad.txt");
        byte[] bytes = {(byte) 0xFF, (byte) 0xFE, (byte) 0xFA};
        Files.write(csv, bytes);

        assertThrows(CSVImportException.class, () ->
                service.importParticipantsFromCSV(csv.toString()));
    }
}
