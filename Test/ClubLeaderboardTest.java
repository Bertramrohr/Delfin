
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ClubLeaderboardTest {

    @Test
    void testTop5SplitsJuniorAndSeniorAndKeepsMultipleResultsPerSwimmer() {

        // Arrange
        Club club = new Club();

        club.getMembers().clear();
        club.getResults().clear();

        ActiveMember junior1 = new ActiveMember(
                "Junior Hurtig",
                1,
                LocalDate.now().minusYears(15),
                "Vej 1",
                "11111111",
                "j1@example.com",
                LocalDate.now()
        );

        ActiveMember senior1 = new ActiveMember(
                "Senior Hurtig",
                2,
                LocalDate.now().minusYears(22),
                "Vej 2",
                "22222222",
                "s1@example.com",
                LocalDate.now()
        );

        club.addMember(junior1);
        club.addMember(senior1);

        Discipline crawl = new Discipline("Crawl");

        // Junioren får to resultater
        club.addResult(new TrainingResult(
                1, 35.0, LocalDate.now(), crawl, 50
        ));

        club.addResult(new TrainingResult(
                1, 30.2, LocalDate.now(), crawl, 50
        ));

        // Senioren får ét resultat
        club.addResult(new TrainingResult(
                2, 26.8, LocalDate.now(), crawl, 50
        ));

        ResultService resultService = new ResultService(club, null);

        // Act
        Map<String, Map<String, List<LeaderboardEntry>>> top5 =
                resultService.getTop5SwimmersByDisciplineAndAgeGroup();

        List<LeaderboardEntry> juniorCrawl =
                top5.get("Crawl").get("JUNIOR");

        List<LeaderboardEntry> seniorCrawl =
                top5.get("Crawl").get("SENIOR");

        // Assert - Junior
        assertEquals(2, juniorCrawl.size());

        assertEquals(30.2, juniorCrawl.get(0).result().getTime(), 0.001);
        assertEquals(35.0, juniorCrawl.get(1).result().getTime(), 0.001);

        // Begge resultater skal tilhøre samme svømmer
        assertEquals(1, juniorCrawl.get(0).result().getMemberId());
        assertEquals(1, juniorCrawl.get(1).result().getMemberId());

        // Assert - Senior
        assertEquals(1, seniorCrawl.size());

        assertEquals(26.8, seniorCrawl.get(0).result().getTime(), 0.001);
        assertEquals(2, seniorCrawl.get(0).result().getMemberId());
    }
}

