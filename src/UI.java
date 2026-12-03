
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class UI {

    private final Club club;
    private final MemberService memberService;
    private final ResultService resultService;

    public UI(Club club,
              MemberService memberService,
              ResultService resultService) {

        this.club = club;
        this.memberService = memberService;
        this.resultService = resultService;
    }

    public void run() {

        boolean running = true;

        while (running) {

            IO.println("\n--- SVØMMEKLUBBEN DELFINEN ---");
            IO.println("1. Formand");
            IO.println("2. Kasserer");
            IO.println("3. Træner");
            IO.println("4. Afslut");

            int choice = readInt("Vælg: ");

            switch (choice) {
                case 1 -> chairmanMenu();
                case 2 -> cashierMenu();
                case 3 -> trainerMenu();
                case 4 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    // FORMÅND
    private void chairmanMenu() {

        boolean running = true;

        while (running) {

            IO.println("\n--- FORMAND ---");
            IO.println("1. Se medlemmer");
            IO.println("2. Opret medlem");
            IO.println("3. Ændre medlemskab");
            IO.println("4. Top 5");
            IO.println("5. Fuldt leaderboard");
            IO.println("0. Tilbage");

            switch (readInt("Vælg: ")) {
                case 1 -> showMembers();
                case 2 -> createMember();
                case 3 -> changeMembership();
                case 4 -> showTop5();
                case 5 -> showFullLeaderboard();
                case 0 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    // KASSERER
    private void cashierMenu() {

        boolean running = true;

        while (running) {

            IO.println("\n--- KASSERER ---");
            IO.println("1. Økonomisk overblik");
            IO.println("2. Se medlemmer i restance");
            IO.println("3. Ændre betalingsstatus");
            IO.println("0. Tilbage");

            switch (readInt("Vælg: ")) {
                case 1 -> showFinancialOverview();
                case 2 -> showMembersInArrears();
                case 3 -> changePaymentStatus();
                case 0 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    // TRÆNER
    private void trainerMenu() {

        boolean running = true;

        while (running) {

            IO.println("\n--- TRÆNER ---");
            IO.println("1. Søg medlem");
            IO.println("2. Tilføj medlem til hold");
            IO.println("3. Se hold");
            IO.println("4. Opret resultat");
            IO.println("5. Søg resultater");
            IO.println("6. Se alle resultater");
            IO.println("0. Tilbage");

            switch (readInt("Vælg: ")) {
                case 1 -> searchMember();
                case 2 -> addMemberToTeam();
                case 3 -> showTeams();
                case 4 -> createResult();
                case 5 -> searchResults();
                case 6 -> showResults();
                case 0 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    // MEDLEMMER
    private void showMembers() {

        for (Member member : club.getMembers()) {
            IO.println(member);
        }
    }

    private void createMember() {

        String name = IO.readln("Navn: ");
        int id = readInt("Medlemsnummer: ");
        LocalDate birthday =
                readDate("Fødselsdato (yyyy-mm-dd): ");

        String address = IO.readln("Adresse: ");
        String phone = IO.readln("Telefon: ");
        String email = IO.readln("Email: ");

        IO.println("1. Aktiv");
        IO.println("2. Passiv");
        IO.println("3. Konkurrencesvømmer");
        IO.println("4. Motionist");

        int type = readInt("Medlemstype: ");

        Member member = switch (type) {

            case 1 -> new ActiveMember(
                    name, id, birthday, address,
                    phone, email, LocalDate.now()
            );

            case 2 -> new PassiveMember(
                    name, id, birthday, address,
                    phone, email, LocalDate.now()
            );

            case 3 -> new CompetitiveSwimmer(
                    name, id, birthday, address,
                    phone, email, LocalDate.now()
            );

            case 4 -> new Exerciser(
                    name, id, birthday, address,
                    phone, email, LocalDate.now()
            );

            default -> null;
        };

        if (member == null) {
            IO.println("Ugyldig medlemstype.");
            return;
        }

        if (member instanceof CompetitiveSwimmer swimmer) {

            String disciplines =
                    IO.readln("Discipliner, adskilt med komma: ");

            for (String discipline : disciplines.split(",")) {
                swimmer.addDiscipline(discipline.trim());
            }
        }

        try {
            memberService.createMember(member);
            IO.println("Medlem oprettet.");

        } catch (Exception e) {
            IO.println(
                    "Kunne ikke oprette medlem: " + e.getMessage()
            );
        }
    }

    private void changeMembership() {

        int id = readInt("Medlemsnummer: ");

        IO.println("1. Aktiv");
        IO.println("2. Passiv");
        IO.println("3. Konkurrencesvømmer");
        IO.println("4. Motionist");

        int type = readInt("Ny medlemstype: ");

        try {
            memberService.changeMembershipType(id, type);
            IO.println("Medlemskab ændret.");

        } catch (Exception e) {
            IO.println("Fejl: " + e.getMessage());
        }
    }

    // ØKONOMI
    private void showFinancialOverview() {

        IO.println(
                "Forventet indkomst: "
                        + memberService.calculateTotalFee() + " kr."
        );

        IO.println(
                "Indbetalt: "
                        + memberService.calculateCollectedIncome() + " kr."
        );

        IO.println(
                "Restance: "
                        + memberService.calculateTotalArrears() + " kr."
        );
    }

    private void showMembersInArrears() {

        List<Member> members =
                memberService.getMembersInArrears();

        if (members.isEmpty()) {
            IO.println("Ingen medlemmer i restance.");
            return;
        }

        for (Member member : members) {

            IO.println(
                    member.getName()
                            + " - " + member.getMemberID()
                            + " - " + member.getArrears() + " kr."
            );
        }
    }

    private void changePaymentStatus() {

        int id = readInt("Medlemsnummer: ");

        IO.println("1. Betalt");
        IO.println("2. Ikke betalt");

        int choice = readInt("Vælg status: ");

        if (choice != 1 && choice != 2) {
            IO.println("Ugyldigt valg.");
            return;
        }

        try {
            memberService.changePaymentStatus(id, choice == 1);
            IO.println("Betalingsstatus ændret.");

        } catch (Exception e) {
            IO.println("Fejl: " + e.getMessage());
        }
    }

    // SØG MEDLEM
    private void searchMember() {

        int id = readInt("Medlemsnummer: ");

        Member member = club.findMemberById(id);

        if (member == null) {
            IO.println("Medlem ikke fundet.");
        } else {
            IO.println(member);
        }
    }

    // HOLD
    private void addMemberToTeam() {

        int id = readInt("Medlemsnummer: ");

        List<Team> teams = club.getTeams();

        for (int i = 0; i < teams.size(); i++) {
            IO.println((i + 1) + ". " + teams.get(i));
        }

        int choice = readInt("Vælg hold: ");

        if (choice < 1 || choice > teams.size()) {
            IO.println("Ugyldigt hold.");
            return;
        }

        boolean success = club.addMemberToTeam(
                id,
                teams.get(choice - 1)
        );

        if (success) {
            IO.println("Medlem tilføjet til holdet.");
        } else {
            IO.println(
                    "Medlemmet findes ikke eller er ikke konkurrencesvømmer."
            );
        }
    }

    private void showTeams() {

        for (Team team : club.getTeams()) {

            IO.println("\n" + team);

            for (Member member : team.getMembers()) {

                IO.println(
                        member.getName()
                                + " (" + member.getMemberID() + ")"
                );
            }
        }
    }

    // RESULTATER
    private void createResult() {

        int id = readInt("Medlemsnummer: ");

        Member member = club.findMemberById(id);

        if (member == null) {
            IO.println("Medlem findes ikke.");
            return;
        }

        IO.println("1. Træningsresultat");
        IO.println("2. Konkurrenceresultat");

        int type = readInt("Resultattype: ");

        if (type != 1 && type != 2) {
            IO.println("Ugyldigt valg.");
            return;
        }

        String disciplineName = IO.readln("Disciplin: ");
        int distance = readInt("Distance: ");
        double time = readDouble("Tid i sekunder: ");

        LocalDate date =
                readDate("Dato (yyyy-mm-dd): ");

        Discipline discipline =
                new Discipline(disciplineName);

        Result result;

        if (type == 1) {

            result = new TrainingResult(
                    id,
                    time,
                    date,
                    discipline,
                    distance
            );

        } else {

            int placement = readInt("Placering: ");
            String event = IO.readln("Stævne: ");

            result = new CompetitionResult(
                    id,
                    time,
                    date,
                    discipline,
                    distance,
                    placement,
                    event
            );
        }

        try {
            resultService.addResult(result);

            IO.println(
                    "Resultat oprettet for " + member.getName()
            );

        } catch (Exception e) {
            IO.println("Fejl: " + e.getMessage());
        }
    }

    private void searchResults() {

        int id = readInt("Medlemsnummer: ");

        List<Result> results =
                resultService.getResultsByMemberId(id);

        if (results.isEmpty()) {
            IO.println("Ingen resultater fundet.");
            return;
        }

        for (Result result : results) {
            printResult(result);
        }
    }

    private void showResults() {

        for (Result result : club.getResults()) {
            printResult(result);
        }
    }

    private void printResult(Result result) {

        Member member =
                club.findMemberById(result.getMemberId());

        String name = member == null
                ? "Ukendt medlem"
                : member.getName();

        IO.println("\nMedlem: " + name);
        IO.println("ID: " + result.getMemberId());
        IO.println("Disciplin: " + result.getDiscipline());
        IO.println("Distance: " + result.getDistance());
        IO.println("Tid: " + result.getTime());
        IO.println("Dato: " + result.getDate());

        if (result instanceof CompetitionResult competition) {

            IO.println(
                    "Stævne: " + competition.getCompetitionName()
            );

            IO.println(
                    "Placering: " + competition.getPlacement()
            );
        }
    }

    // TOP 5
    private void showTop5() {

        Map<String, Map<String, List<LeaderboardEntry>>> overview =
                resultService.getTop5SwimmersByDisciplineAndAgeGroup();

        if (overview.isEmpty()) {
            IO.println("Der er ingen resultater at vise.");
            return;
        }

        for (String discipline : overview.keySet()) {

            IO.println(
                    "\n========== " + discipline + " =========="
            );

            IO.println("\n--- JUNIOR ---");

            List<LeaderboardEntry> juniors =
                    overview.get(discipline).get("JUNIOR");

            printLeaderboard(juniors);

            IO.println("\n--- SENIOR ---");

            List<LeaderboardEntry> seniors =
                    overview.get(discipline).get("SENIOR");

            printLeaderboard(seniors);
        }
    }

    private void printLeaderboard(
            List<LeaderboardEntry> entries) {

        if (entries == null || entries.isEmpty()) {
            IO.println("Ingen resultater.");
            return;
        }

        for (LeaderboardEntry entry : entries) {

            IO.println(
                    entry.rank() + ". "
                            + entry.member().getName()
                            + " - "
                            + entry.result().getTime()
                            + " sek."
            );
        }
    }

    // FULDT LEADERBOARD
    private void showFullLeaderboard() {

        String discipline = IO.readln(
                "Disciplin (eller 'alle'): "
        );

        IO.println("1. Alle aldre");
        IO.println("2. Junior");
        IO.println("3. Senior");

        int choice = readInt("Vælg: ");

        String ageGroup = switch (choice) {
            case 2 -> "JUNIOR";
            case 3 -> "SENIOR";
            default -> "alle";
        };

        List<LeaderboardEntry> entries =
                resultService.getFullLeaderboard(
                        discipline,
                        ageGroup
                );

        if (entries.isEmpty()) {
            IO.println("Ingen resultater fundet.");
            return;
        }

        for (LeaderboardEntry entry : entries) {

            IO.println(
                    entry.rank() + ". "
                            + entry.member().getName()
                            + " - "
                            + entry.result().getDiscipline()
                            + " - "
                            + entry.result().getTime()
                            + " sek."
            );
        }
    }

    // INPUT-METODER
    private int readInt(String prompt) {

        while (true) {

            try {
                return Integer.parseInt(
                        IO.readln(prompt).trim()
                );

            } catch (NumberFormatException e) {
                IO.println("Indtast et gyldigt heltal.");
            }
        }
    }

    private double readDouble(String prompt) {

        while (true) {

            try {
                return Double.parseDouble(
                        IO.readln(prompt).trim()
                );

            } catch (NumberFormatException e) {
                IO.println("Indtast et gyldigt tal.");
            }
        }
    }

    private LocalDate readDate(String prompt) {

        while (true) {

            try {
                return LocalDate.parse(
                        IO.readln(prompt).trim()
                );

            } catch (RuntimeException e) {
                IO.println(
                        "Brug datoformatet yyyy-mm-dd."
                );
            }
        }
    }
}
