
import java.util.*;

public class ResultService {

    private final Club club;
    private final ResultRepository repository;

    public ResultService(Club club, ResultRepository repository) {
        this.club = club;
        this.repository = repository;
    }

    // Tilføjer et nyt resultat
    public void addResult(Result result) throws Exception {

        if (result == null) {
            throw new IllegalArgumentException(
                    "Resultat må ikke være null."
            );
        }

        if (club.findMemberById(result.getMemberId()) == null) {
            throw new IllegalArgumentException(
                    "Medlem findes ikke."
            );
        }

        club.addResult(result);
        repository.saveAll(club.getResults());
    }

    // Henter alle resultater for et bestemt medlem
    public List<Result> getResultsByMemberId(int id) {

        List<Result> results = new ArrayList<>();

        for (Result result : club.getResults()) {
            if (result.getMemberId() == id) {
                results.add(result);
            }
        }

        results.sort(
                Comparator.comparingDouble(Result::getTime)
        );

        return results;
    }

    // Normaliserer disciplinnavne, så fx "Ryg Crawl"
    // og "rygcrawl" bliver sammenlignet ens.
    private String normalizeDiscipline(String discipline) {

        if (discipline == null) {
            return "";
        }

        return discipline
                .trim()
                .toLowerCase()
                .replaceAll("[\\s_-]", "");
    }

    // Henter alle resultater med mulighed for filtrering
    // på disciplin og aldersgruppe.
    public List<LeaderboardEntry> getFullLeaderboard(
            String disciplineFilter,
            String ageGroupFilter) {

        List<LeaderboardEntry> entries = new ArrayList<>();

        for (Result result : club.getResults()) {

            Member member = club.findMemberById(
                    result.getMemberId()
            );

            if (member == null) {
                continue;
            }

            String disciplineName =
                    result.getDiscipline().getName();

            // Filtrering på disciplin
            if (disciplineFilter != null
                    && !disciplineFilter.isBlank()
                    && !disciplineFilter.equalsIgnoreCase("alle")) {

                if (!normalizeDiscipline(disciplineName)
                        .equals(normalizeDiscipline(disciplineFilter))) {
                    continue;
                }
            }

            // Find aldersgruppe
            String ageGroup = member.calculateAge() < 18
                    ? "JUNIOR"
                    : "SENIOR";

            // Filtrering på aldersgruppe
            if (ageGroupFilter != null
                    && !ageGroupFilter.isBlank()
                    && !ageGroupFilter.equalsIgnoreCase("alle")
                    && !ageGroup.equalsIgnoreCase(ageGroupFilter)) {
                continue;
            }

            entries.add(
                    new LeaderboardEntry(
                            0,
                            member,
                            ageGroup,
                            result
                    )
            );
        }

        // Hurtigste tid først
        entries.sort(
                Comparator.comparingDouble(
                        entry -> entry.result().getTime()
                )
        );

        // Tildel placeringer
        List<LeaderboardEntry> ranked = new ArrayList<>();

        for (int i = 0; i < entries.size(); i++) {

            LeaderboardEntry entry = entries.get(i);

            ranked.add(
                    new LeaderboardEntry(
                            i + 1,
                            entry.member(),
                            entry.ageGroup(),
                            entry.result()
                    )
            );
        }

        return ranked;
    }

    // Top 5 for en bestemt Discipline
    public List<LeaderboardEntry> getTop5(
            Discipline discipline,
            String ageGroup) {

        if (discipline == null) {
            throw new IllegalArgumentException(
                    "Disciplin må ikke være null."
            );
        }

        return getTop5(discipline.getName(), ageGroup);
    }

    // Top 5 for et disciplinnavn
    public List<LeaderboardEntry> getTop5(
            String discipline,
            String ageGroup) {

        List<LeaderboardEntry> allEntries =
                getFullLeaderboard(discipline, ageGroup);

        List<LeaderboardEntry> top5 = new ArrayList<>();

        // Vi tager de fem hurtigste RESULTATER.
        // Der fjernes ikke gentagne svømmere.
        for (int i = 0; i < Math.min(5, allEntries.size()); i++) {

            LeaderboardEntry entry = allEntries.get(i);

            top5.add(
                    new LeaderboardEntry(
                            i + 1,
                            entry.member(),
                            entry.ageGroup(),
                            entry.result()
                    )
            );
        }

        return top5;
    }

    // Finder alle discipliner, der faktisk findes i resultaterne,
    // og samler Top 5 for junior og senior.
    public Map<String, Map<String, List<LeaderboardEntry>>>
    getTop5SwimmersByDisciplineAndAgeGroup() {

        Map<String, Map<String, List<LeaderboardEntry>>> overview =
                new LinkedHashMap<>();

        // Find disciplinerne fra de faktiske resultater
        Map<String, String> disciplines = new LinkedHashMap<>();

        for (Result result : club.getResults()) {

            if (result.getDiscipline() == null) {
                continue;
            }

            String disciplineName =
                    result.getDiscipline().getName();

            String normalized =
                    normalizeDiscipline(disciplineName);

            if (!normalized.isEmpty()) {
                disciplines.putIfAbsent(
                        normalized,
                        disciplineName.trim()
                );
            }
        }

        // Opret Top 5 for hver disciplin og aldersgruppe
        for (String discipline : disciplines.values()) {

            Map<String, List<LeaderboardEntry>> ageGroups =
                    new LinkedHashMap<>();

            ageGroups.put(
                    "JUNIOR",
                    getTop5(discipline, "JUNIOR")
            );

            ageGroups.put(
                    "SENIOR",
                    getTop5(discipline, "SENIOR")
            );

            overview.put(discipline, ageGroups);
        }

        return overview;
    }
}
