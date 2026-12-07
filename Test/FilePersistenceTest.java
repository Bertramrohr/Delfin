import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FilePersistenceTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadMembersPreservesPaidAndDisciplines() throws IOException {
        Path file = tempDir.resolve("members_test.csv");

        CompetitiveSwimmer swimmer = new CompetitiveSwimmer(
                "Freja Lind",
                301,
                LocalDate.of(2010, 3, 12),
                "Parkvej 2",
                "55667788",
                "freja@example.com",
                LocalDate.of(2026, 1, 10)
        );
        swimmer.addDiscipline("Crawl");
        swimmer.addDiscipline("Rygcrawl");
        swimmer.setPaid(true);

        MemberRepository repository = new MemberRepository(file.toString());
        repository.saveAll(List.of(swimmer));

        List<Team> teams = new ArrayList<>();
        List<Member> loaded = repository.loadAll(teams);

        assertEquals(1, loaded.size());
        assertInstanceOf(CompetitiveSwimmer.class, loaded.get(0));

        CompetitiveSwimmer loadedSwimmer = (CompetitiveSwimmer) loaded.get(0);
        assertEquals("Freja Lind", loadedSwimmer.getName());
        assertTrue(loadedSwimmer.isPaid());
        assertEquals(List.of("Crawl", "Rygcrawl"), loadedSwimmer.getDisciplines());
    }

    @Test
    void testLoadResultsByMemberIdReturnsSortedTimesForTargetMember() throws IOException {
        Path resultsFile = tempDir.resolve("results_test.csv");
        String csvContent = """
                medlemsId,type,time,date,disciplin,distance,placement,event
                555,TRAINING,134.0,2020-12-08,Crawl,50,,
                444,COMPETITION,100.0,2021-01-12,Butterfly,1000,1,VM
                555,COMPETITION,120.5,2026-12-01,Crawl,100,2,EK mesterskab
                """;
        Files.writeString(resultsFile, csvContent);

        Club club = new Club();
        club.addMember(new ActiveMember(
                "Svømmer 555", 555, LocalDate.of(2005, 5, 5),
                "Vej 5", "12345678", "555@example.com", LocalDate.of(2024, 1, 1)
        ));

        ResultRepository repository = new ResultRepository(resultsFile.toString());
        for (Result result : repository.loadAll()) {
            club.addResult(result);
        }

        ResultService resultService = new ResultService(club, repository);
        List<Result> member555Results = resultService.getResultsByMemberId(555);

        assertEquals(2, member555Results.size());
        assertEquals(120.5, member555Results.get(0).getTime());
        assertEquals(134.0, member555Results.get(1).getTime());
    }
}