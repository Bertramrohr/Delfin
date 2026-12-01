import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
public class Club {
    private List<Member> members;
    private List<Result> results;
    private List<Team> teams;

    public Club() {
        members = new ArrayList<>();
        results = new ArrayList<>();
        teams = new ArrayList<>();

        teams.add(new Team("Frøerne (Under 18)", null));
        teams.add(new Team("Hajerne (18-60)(", null));
        teams.add(new Team("delfinerne (Over 60)", null));

        FileLoader fileLoader = new FileLoader();

//        try {
//            teams = fileLoader.loadTeams("teams.csv");
//        } catch (IOException e) {
//            IO.println("Kunne ikke læse teams: " + e.getMessage());
//        }

        try {
            members = fileLoader.loadMembers("memberInfo.csv", teams);
        } catch (IOException e) {
            IO.println("Kunne ikke indlæse medlemmer: " + e.getMessage());
        }

        results = new ArrayList<>();

        try {
            results = fileLoader.loadResults("swimmingResults.csv");
        } catch (IOException e) {
            IO.println("Kunne ikke indlæse resultater: " + e.getMessage());
        }
    }


    public List<Member> getMembers() {
        return members;
    }

    public void addMember(Member member) {
        if (member != null) {
            members.add(member);
        }
    }


    public Member findMemberById(int id) {

        for (Member member : members) {
            if (member.getMemberID() == id) {
                return member;
            }
        }

        return null;
    }

    // Samlet forventet årlig indkomst fra alle medlemmer
    public double calculateTotalFee() {
        double total = 0;

        for (Member member : members) {
            total += member.calculateFee();
        }

        return total;
    }

    // Samlet faktisk indbetalt kontingent
    public double calculateCollectedIncome() {
        double total = 0;

        for (Member member : members) {
            if (member.isPaid()) {
                total += member.calculateFee();
            }
        }

        return total;
    }

    // Samlet restanceværdi
    public double calculateTotalArrears() {
        double total = 0;

        for (Member member : members) {
            total += member.getArrears();
        }

        return total;
    }

    // Find alle medlemmer, der ikke har betalt
    public List<Member> getMembersInArrears() {
        List<Member> membersInArrears = new ArrayList<>();

        for (Member member : members) {
            if (!member.isPaid()) {
                membersInArrears.add(member);
            }
        }

        return membersInArrears;
    }

    public void addResult(Result result) {
        results.add(result);
    }

    public List<Result> getResults() {
        return results;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public void addToTeam(Team team){
        teams.add(team);
    }

    public boolean addMemberToTeam(int memberID, Team team) {

        Member member = findMemberById(memberID);

        if (member == null || team == null) {
            return false;
        }

        if (!(member instanceof CompetitiveSwimmer)) {
            return false;
        }

        if (member.getTeam() != null) {
            member.getTeam().getMembers().remove(member);
        }

        member.setTeam(team);
        team.addMember(member);

        return true;
    }
    public class TopSwimmerEntry {
        private final Member member;
        private final Result bestResult;

        public TopSwimmerEntry(Member member, Result bestResult) {
            this.member = member;
            this.bestResult = bestResult;
        }

        public Member getMember() {
            return member;
        }

        public Result getBestResult() {
            return bestResult;
        }
    }
    public static final List<String> MAIN_DISCIPLINES = List.of(
            "butterfly",
            "crawl",
            "rygcrawl",
            "brystsvømning"
    );

    /**
     * Returnerer top 5 hurtigste svømmere pr. disciplin, opdelt i:
     * - "JUNIOR" (alder < 18)
     * - "SENIOR" (alder >= 18)
     * Map-struktur: disciplin -> ("JUNIOR" / "SENIOR" -> liste med op til 5 TopSwimmerEntry)
     */
    public Map<String, Map<String, List<TopSwimmerEntry>>> getTop5SwimmersByDisciplineAndAgeGroup() {
        Map<String, Map<String, List<TopSwimmerEntry>>> overview = new LinkedHashMap<>();

        // Gem hurtigste resultat pr. disciplin -> aldersgruppe -> memberId
        Map<String, Map<String, Map<Integer, TopSwimmerEntry>>> bestPerSwimmer = new HashMap<>();

        for (String discipline : MAIN_DISCIPLINES) {
            overview.put(discipline, new LinkedHashMap<>());
            overview.get(discipline).put("JUNIOR", new ArrayList<>());
            overview.get(discipline).put("SENIOR", new ArrayList<>());

            bestPerSwimmer.put(discipline, new HashMap<>());
            bestPerSwimmer.get(discipline).put("JUNIOR", new HashMap<>());
            bestPerSwimmer.get(discipline).put("SENIOR", new HashMap<>());
        }

        for (Result result : results) {
            if (result == null || result.getDiscipline() == null) {
                continue;
            }

            String disciplineKey = result.getDiscipline().toString().trim().toLowerCase();
            if (!bestPerSwimmer.containsKey(disciplineKey)) {
                continue;
            }

            Member member = findMemberById(result.getMemberId());
            if (member == null) {
                continue;
            }

            String ageGroup = member.calculateAge() < 18 ? "JUNIOR" : "SENIOR";
            Map<Integer, TopSwimmerEntry> swimmerMap = bestPerSwimmer.get(disciplineKey).get(ageGroup);

            TopSwimmerEntry currentBest = swimmerMap.get(member.getMemberID());
            if (currentBest == null || result.getTime() < currentBest.getBestResult().getTime()) {
                swimmerMap.put(member.getMemberID(), new TopSwimmerEntry(member, result));
            }
        }

        for (String discipline : MAIN_DISCIPLINES) {
            for (String ageGroup : List.of("JUNIOR", "SENIOR")) {
                List<TopSwimmerEntry> sorted = new ArrayList<>(bestPerSwimmer.get(discipline).get(ageGroup).values());
                sorted.sort(Comparator.comparingDouble(entry -> entry.getBestResult().getTime()));

                int limit = Math.min(5, sorted.size());
                overview.get(discipline).put(ageGroup, sorted.subList(0, limit));
            }
        }

        return overview;
    }
    public static class LeaderboardEntry {
        private final int rank;
        private final Member member;
        private final String ageGroup;
        private final Result result;

        public LeaderboardEntry(int rank, Member member, String ageGroup, Result result) {
            this.rank = rank;
            this.member = member;
            this.ageGroup = ageGroup;
            this.result = result;
        }

        public int getRank() {
            return rank;
        }

        public Member getMember() {
            return member;
        }

        public String getAgeGroup() {
            return ageGroup;
        }

        public Result getResult() {
            return result;
        }
    }

    /**
     * Returnerer et fuldt leaderboard sorteret efter hurtigste tid.
     * @param disciplineFilter valgfri disciplin (f.eks. "crawl") eller null/"alle" for alle discipliner
     * @param ageGroupFilter valgfri aldersgruppe ("JUNIOR", "SENIOR") eller null/"alle" for alle aldre
     */
    public List<LeaderboardEntry> getFullLeaderboard(String disciplineFilter, String ageGroupFilter) {
        List<LeaderboardEntry> unsorted = new ArrayList<>();

        for (Result result : results) {
            if (result == null) {
                continue;
            }

            String disciplineName = result.getDiscipline() != null
                    ? result.getDiscipline().toString().trim()
                    : "";

            if (disciplineFilter != null
                    && !disciplineFilter.isBlank()
                    && !disciplineFilter.equalsIgnoreCase("alle")
                    && !disciplineName.equalsIgnoreCase(disciplineFilter.trim())) {
                continue;
            }

            Member member = findMemberById(result.getMemberId());
            String ageGroup = (member != null && member.calculateAge() < 18) ? "JUNIOR" : "SENIOR";

            if (ageGroupFilter != null
                    && !ageGroupFilter.isBlank()
                    && !ageGroupFilter.equalsIgnoreCase("alle")
                    && !ageGroup.equalsIgnoreCase(ageGroupFilter.trim())) {
                continue;
            }

            unsorted.add(new LeaderboardEntry(0, member, ageGroup, result));
        }

        unsorted.sort(Comparator.comparingDouble(entry -> entry.getResult().getTime()));

        List<LeaderboardEntry> rankedLeaderboard = new ArrayList<>();
        for (int i = 0; i < unsorted.size(); i++) {
            LeaderboardEntry e = unsorted.get(i);
            rankedLeaderboard.add(new LeaderboardEntry(
                    i + 1,
                    e.getMember(),
                    e.getAgeGroup(),
                    e.getResult()
            ));
        }

        return rankedLeaderboard;
    }
    }