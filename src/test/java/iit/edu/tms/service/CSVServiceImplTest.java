package iit.edu.tms.service;

import iit.edu.tms.exception.CSVImportException;
import iit.edu.tms.model.*;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.repository.impl.InMemoryParticipantRepository;
import iit.edu.tms.service.impl.CSVServiceImpl;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.*;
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

    private Path createTempCSV(String filename, String content) throws IOException {
        Path file = tempDir.resolve(filename);
        Files.writeString(file, content);
        return file;
    }

    @Test
    void testImportParticipants_success() throws Exception {
        String content = """
                ID,Name,Email,Game,Skill,Role,Score,PersonalityType
                P001,John Doe,john@example.com,Chess,7,Strategist,80,Leader
                P002,Jane Roe,jane@example.com,FIFA,5,Defender,60,Thinker
                """;
        Path csv = createTempCSV("success.csv", content);

        CSVImportResult result = service.importParticipantsFromCSV(csv.toString());

        assertEquals(2, result.getSuccessfulIds().size());
        assertTrue(repository.isParticipantIdExist("P001"));
        assertTrue(repository.isParticipantIdExist("P002"));
        assertTrue(result.getErrorIds().isEmpty());
    }

    @Test
    void testImportParticipants_withDuplicates() throws Exception {
        repository.saveParticipant(new Participant("P001", "John Doe", "john@example.com",
                GameType.CHESS, 7, RoleType.STRATEGIST, 80, PersonalityType.LEADER));

        String content = """
                ID,Name,Email,Game,Skill,Role,Score,PersonalityType
                P001,John Doe,john@example.com,Chess,7,Strategist,80,Leader
                P002,Jane Roe,jane@example.com,FIFA,5,Defender,60,Thinker
                """;
        Path csv = createTempCSV("duplicates.csv", content);

        CSVImportResult result = service.importParticipantsFromCSV(csv.toString());

        assertEquals(1, result.getSuccessfulIds().size());
        assertEquals(1, result.getDuplicateIds().size());
        assertEquals(1, result.getDuplicateEmails().size());
    }

    @Test
    void testImportParticipants_withInvalidData() throws Exception {
        String content = """
                ID,Name,Email,Game,Skill,Role,Score,PersonalityType
                P003,Bad Email,bademail,FIFA,5,Defender,60,Thinker
                P004,Invalid Skill,jane@example.com,FIFA,abc,Defender,60,Thinker
                """;
        Path csv = createTempCSV("invalid.csv", content);

        CSVImportResult result = service.importParticipantsFromCSV(csv.toString());

        assertTrue(result.getSuccessfulIds().isEmpty());
        assertEquals(2, result.getErrorIds().size());
        assertTrue(result.getDuplicateIds().isEmpty());
    }

    @Test
    void testImportParticipants_fileNotFound() {
        assertThrows(CSVImportException.class, () -> service.importParticipantsFromCSV("non_existing.csv"));
    }

    @Test
    void testImportParticipants_skillAndScoreBounds() throws Exception {
        String content = """
                ID,Name,Email,Game,Skill,Role,Score,PersonalityType
                P005,Tom Well,tom@example.com,Valorant,10,Attacker,100,Leader
                P006,Low Skill,low@example.com,CS:GO,1,Supporter,10,Balanced
                """;
        Path csv = createTempCSV("bounds.csv", content);

        CSVImportResult result = service.importParticipantsFromCSV(csv.toString());

        assertEquals(2, result.getSuccessfulIds().size());
        Optional<Participant> p1 = repository.findById("P005");
        assertTrue(p1.isPresent());
        assertEquals(10, p1.get().getSkillLevel());
        assertEquals(100, p1.get().getPersonalityScore());
    }

    @Test
    void testEmptyFile() throws Exception {
        Path csv = createTempCSV("empty.csv", "");
        CSVImportResult result = service.importParticipantsFromCSV(csv.toString());
        assertTrue(result.getSuccessfulIds().isEmpty());
        assertTrue(result.getErrorIds().isEmpty());
        assertTrue(result.getDuplicateIds().isEmpty());
        assertTrue(result.getDuplicateEmails().isEmpty());
    }

    @Test
    void testHeaderOnlyFile() throws Exception {
        Path csv = createTempCSV("header.csv", "ID,Name,Email,Game,Skill,Role,Score,PersonalityType");
        CSVImportResult result = service.importParticipantsFromCSV(csv.toString());
        assertTrue(result.getSuccessfulIds().isEmpty());
        assertTrue(result.getErrorIds().isEmpty());
        assertTrue(result.getDuplicateIds().isEmpty());
        assertTrue(result.getDuplicateEmails().isEmpty());
    }

    @Test
    void testQuotedAndWhitespaceValues() throws Exception {
        String content = """
                ID,Name,Email,Game,Skill,Role,Score,PersonalityType
                " P010 "," Alice "," alice@example.com "," Chess "," 8 "," Strategist "," 90 "," Leader "
                """;
        Path csv = createTempCSV("quoted.csv", content);

        CSVImportResult result = service.importParticipantsFromCSV(csv.toString());
        assertEquals(1, result.getSuccessfulIds().size());
        assertEquals("P010", result.getSuccessfulIds().get(0));
        assertTrue(result.getErrorIds().isEmpty());
    }

    @Test
    void testMixedValidInvalidLines() throws Exception {
        String content = """
                ID,Name,Email,Game,Skill,Role,Score,PersonalityType
                P011, Bob, bob@example.com, Chess, 7, Strategist, 85, Leader
                P012, Invalid, not-an-email, FIFA, 8, Attacker, 95, Thinker
                """;
        Path csv = createTempCSV("mixed.csv", content);

        CSVImportResult result = service.importParticipantsFromCSV(csv.toString());
        assertEquals(1, result.getSuccessfulIds().size());
        assertEquals(1, result.getErrorIds().size());
    }

    @Test
    void testReimportDuplicatesDetected() throws Exception {
        String content = """
                ID,Name,Email,Game,Skill,Role,Score,PersonalityType
                P020, John, john@example.com, Chess, 8, Strategist, 88, Leader
                """;
        Path csv = createTempCSV("dup.csv", content);

        CSVImportResult first = service.importParticipantsFromCSV(csv.toString());
        CSVImportResult second = service.importParticipantsFromCSV(csv.toString());

        assertEquals(1, first.getSuccessfulIds().size());
        assertTrue(second.getSuccessfulIds().isEmpty());
        assertEquals(1, second.getDuplicateIds().size());
        assertEquals("P020", second.getDuplicateIds().get(0));
    }
}
