
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
public class UI {

    private final Club club;

    public UI(Club club) {
        this.club = club;
    }

    public void run() throws IOException {

        boolean running = true;

        while (running) {
            showMenu();
            int choice = readInt("Vælg et nummer fra hovedmenuen: ");

            switch (choice) {
                case 1 -> chairmanMenu();
                case 2 -> cashierMenu();
                case 3 -> trainerMenu();
                case 4 -> running = false;
                default -> IO.println("Ugyldigt valg, indtast gyldigt tal.");
            }
        }

        IO.println("Tak for at besøge Svømmeklubben Delfinen!");
    }

    // HOVEDMENU
    private void showMenu() {
        IO.println("Velkommen til Svømmeklubben Delfinen");
        IO.println();
        IO.println("1. Formand");
        IO.println("2. Kasserer");
        IO.println("3. Træner");
        IO.println("4. Slut programmet");
        IO.println();
    }

    // ADMINISTRATORMENU
    private void chairmanMenu() throws IOException {

        boolean running = true;

        while (running) {
            IO.println("Menu for formand");
            IO.println();
            IO.println("1. Medlemskab");
            IO.println("2. TOP 5 Leaderboard");
            IO.println("Full Leaderboard");
            IO.println("0. Tilbage");

            int choice = readInt("Vælg et nummer fra menuen: ");

            switch (choice) {
                case 1 -> chairmanMembership();
                case 2 -> showTop5SwimmersOverview();
                case 3 -> showFullLeaderboard();
                case 0 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    private void chairmanMembership() throws IOException {

        boolean running = true;

        while (running) {
            IO.println("Medlemskabsmenu");
            IO.println();
            IO.println("1. Se alle medlemmer");
            IO.println("2. Opret medlem");
            IO.println("3. Ændre medlemskab");
            IO.println("0. Tilbage");

            int choice = readInt("Vælg et nummer: ");

            switch (choice) {
                case 1 -> allMemberInfo();
                case 2 -> createMember();
                case 3 -> changeMembershipType();
                case 0 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    // KASSERERMENU
    private void cashierMenu() throws IOException {

        boolean running = true;

        while (running) {
            IO.println("Menu for kasserer");
            IO.println();
            IO.println("1. Ændre medlemskab");
            IO.println("2. Medlemmer i restance");
            IO.println("3. Data og information");
            IO.println("4. Økonomisk overblik");
            IO.println("5. Sæt betalingsstatus (paid true/false)");
            IO.println("0. Tilbage");
            IO.println();

            int choice = readInt("Vælg et nummer fra menuen: ");

            switch (choice) {
                case 1 -> changeMembershipType();
                case 2 -> showMembersInArrears();
                case 3 -> memberInformation();
                case 4 -> showFinancialOverview();
                case 5 -> setMemberPaidStatus();
                case 0 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    // SÆT BETALINGSSTATUS (TRUE / FALSE) FOR ET MEDLEM
    private void setMemberPaidStatus() throws IOException {

        IO.println("\n--- Opdater betalingsstatus ---");

        int id = readInt("Indtast medlemsnummer: ");
        Member member = club.findMemberById(id);

        if (member == null) {
            IO.println("Fandt intet medlem med medlemsnummer: " + id);
            return;
        }

        IO.println("Medlem: " + member.getName()
                + " | Medlemstype: " + member.getMembershipType()
                + " | Nuværende paid: " + member.isPaid());

        IO.println("1. Sæt paid til true (betalt)");
        IO.println("2. Sæt paid til false (ikke betalt / restance)");

        int choice = readInt("Vælg status: ");

        switch (choice) {
            case 1 -> member.setPaid(true);
            case 2 -> member.setPaid(false);
            default -> {
                IO.println("Ugyldigt valg. Betalingsstatus blev ikke ændret.");
                return;
            }
        }

        FileSaver saver = new FileSaver();
        saver.saveMembers(club.getMembers(), "memberInfo.csv");

        IO.println("Betalingsstatus for " + member.getName()
                + " er nu sat til: " + member.isPaid());
    }

    // ØKONOMISK OVERBLIK
    private void showFinancialOverview() {

        IO.println("\n--- Økonomisk overblik ---");

        IO.println("Forventet årlig indkomst: "
                + club.calculateTotalFee() + " kr.");

        IO.println("Faktisk indbetalt: "
                + club.calculateCollectedIncome() + " kr.");

        IO.println("Samlet restance: "
                + club.calculateTotalArrears() + " kr.");
    }

    // VIS MEDLEMMER I RESTANCE
    private void showMembersInArrears() {

        IO.println("\n--- Medlemmer i restance ---");

        List<Member> membersInArrears =
                club.getMembersInArrears();

        if (membersInArrears.isEmpty()) {
            IO.println("Ingen medlemmer er i restance.");
            return;
        }

        for (Member member : membersInArrears) {

            IO.println("Navn: " + member.getName());
            IO.println("Medlemsnummer: " + member.getMemberID());
            IO.println("Medlemstype: " + member.getMembershipType());
            IO.println("Skyldigt beløb: "
                    + member.getArrears() + " kr.");
            IO.println("-------------------------");
        }
    }

    // ADMINISTRATOR: DATA OG INFORMATION
    private void memberInformation() throws IOException {

        boolean running = true;

        while (running) {
            IO.println("\n--- Data og information ---");
            IO.println("1. Holdoplysninger");
            IO.println("2. Kontaktinformation");
            IO.println("3. Resultater");
            IO.println("0. Tilbage");

            int choice = readInt("Vælg et nummer: ");

            switch (choice) {
                case 1 -> seeAllTeamsAndMembers();
                case 2 -> searchMemberById();
                case 3 -> seeAllResults();
                case 0 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    // TRÆNERMENU
    private void trainerMenu() throws IOException {

        boolean running = true;

        while (running) {
            IO.println("Menu for træner");
            IO.println("1. Søg i medlemmer (via medlemsnummer)");
            IO.println("2. Tilføj medlem til et hold");
            IO.println("3. Se alle hold og medlemmer");
            IO.println("4. Opret resultater");
            IO.println("5. Søg tider for et medlem (via medlemsnummer)");
            IO.println("6. Se alle resultater");
            IO.println("0. Tilbage");

            int choice = readInt("Vælg et nummer: ");

            switch (choice) {
                case 1 -> searchMemberById();
                case 2 -> addMemberToATeam();
                case 3 -> seeAllTeamsAndMembers();
                case 4 -> createResults();
                case 5 -> searchResultsByMemberId();
                case 6 -> seeAllResults();
                case 0 -> running = false;
                default -> IO.println("Ugyldigt valg.");
            }
        }
    }

    // SØG TIDER FOR ET SPECIFIKT MEDLEM VIA MEDLEMSNUMMER
    private void searchResultsByMemberId() throws IOException {

        int id = readInt("Indtast svømmerens medlemsnummer: ");
        Member member = club.findMemberById(id);
        String memberName = (member != null) ? member.getName() : "Ukendt medlem";

        FileLoader loader = new FileLoader();
        List<Result> memberResults = loader.loadResultsByMemberId("swimmingResults.csv", id);

        if (memberResults.isEmpty()) {
            IO.println("\nIngen tider fundet for " + memberName + " (ID: " + id + ").");
            return;
        }

        IO.println("\n--- Tider for " + memberName + " (ID: " + id + ") ---");
        for (Result result : memberResults) {
            printResultWithMemberName(result);
        }
    }

    // VIS ALLE MEDLEMMERS INFORMATION
    private void allMemberInfo() throws IOException {
        for (Member member : club.getMembers()) {
            IO.println(
                    "Medlems navn: " + member.getName()
                            + "\nMedlems nummer: " + member.getMemberID()
                            + "\nMedlemskabstype: " + member.getMembershipType()
                            + "\nTlf: " + member.getPhoneNumber()
                            + "\nBetalt (paid): " + member.isPaid()
                            + "\n"
            );
        }
    }

    // OPRET NYT MEDLEM
    private void createMember() throws IOException {

        IO.println("\n--- Opret nyt medlem ---");

        String name = IO.readln("Indtast navn: ");
        int id = readInt("Indtast medlemsnummer: ");
        LocalDate birthday =
                readDate("Indtast fødselsdato (yyyy-mm-dd): ");

        String address = IO.readln("Indtast din adresse: ");
        String phoneNumber = IO.readln("Indtast dit telefonnummer: ");
        String email = IO.readln("Indtast din Email: ");


        LocalDate signUpDate = LocalDate.now();

        IO.println("Vælg medlemstypen");
        IO.println("1. Aktivt medlem");
        IO.println("2. Passivt medlem");
        IO.println("3. Konkurrencesvømmer");
        IO.println("4. Motionist");

        int choice = readInt("Vælg medlemstype: ");

        Member member = null;

        switch (choice) {

            case 1 -> member = new ActiveMember(
                    name, id, birthday, address,
                    phoneNumber, email, signUpDate
            );

            case 2 -> member = new PassiveMember(
                    name, id, birthday, address,
                    phoneNumber, email, signUpDate
            );

            case 3 -> {

                CompetitiveSwimmer swimmer =
                        new CompetitiveSwimmer(
                                name, id, birthday, address,
                                phoneNumber, email, signUpDate
                        );

                String disciplines = IO.readln(
                        "Indtast discipliner (adskilt med komma): "
                );

                for (String discipline : disciplines.split(",")) {
                    if (!discipline.trim().isEmpty()) {
                        swimmer.addDiscipline(discipline.trim());
                    }
                }

                member = swimmer;
            }

            case 4 -> member = new Exerciser(
                    name,
                    id,
                    birthday,
                    address,
                    phoneNumber,
                    email,
                    signUpDate
            );

            default -> {
                IO.println("Ugyldigt valg, medlemmet blev ikke oprettet.");
                return;
            }
        }

        club.addMember(member);

        FileSaver saver = new FileSaver();
        saver.saveMembers(club.getMembers(), "memberInfo.csv");

        IO.println("Medlem oprettet!");
    }

    // ÆNDRE MEDLEMSKABSTYPE
    private void changeMembershipType() throws IOException {

        IO.println("\nÆndre medlemskabstypen");

        int id = readInt("Indtast medlemsnummeret: ");

        Member oldMemberInfo = club.findMemberById(id);

        if (oldMemberInfo == null) {
            IO.println("Medlemsnummer eksisterer ikke.");
            return;
        }

        IO.println("Nuværende medlemstype: "
                + oldMemberInfo.getMembershipType());

        IO.println("Vælg den nye medlemstype:");
        IO.println("1. Aktiv");
        IO.println("2. Passiv");
        IO.println("3. Konkurrencesvømmer");
        IO.println("4. Motionist");

        int newMembershipType =
                readInt("Vælg medlemstype (tal): ");

        Member newMembershipInfo;

        switch (newMembershipType) {

            case 1 -> newMembershipInfo = new ActiveMember(
                    oldMemberInfo.getName(),
                    oldMemberInfo.getMemberID(),
                    oldMemberInfo.getBirthday(),
                    oldMemberInfo.getAdress(),
                    oldMemberInfo.getPhoneNumber(),
                    oldMemberInfo.getEmail(),
                    oldMemberInfo.getSignUpDate()
            );

            case 2 -> newMembershipInfo = new PassiveMember(
                    oldMemberInfo.getName(),
                    oldMemberInfo.getMemberID(),
                    oldMemberInfo.getBirthday(),
                    oldMemberInfo.getAdress(),
                    oldMemberInfo.getPhoneNumber(),
                    oldMemberInfo.getEmail(),
                    oldMemberInfo.getSignUpDate()
            );

            case 3 -> newMembershipInfo = new CompetitiveSwimmer(
                    oldMemberInfo.getName(),
                    oldMemberInfo.getMemberID(),
                    oldMemberInfo.getBirthday(),
                    oldMemberInfo.getAdress(),
                    oldMemberInfo.getPhoneNumber(),
                    oldMemberInfo.getEmail(),
                    oldMemberInfo.getSignUpDate()
            );

            case 4 -> newMembershipInfo = new Exerciser(
                    oldMemberInfo.getName(),
                    oldMemberInfo.getMemberID(),
                    oldMemberInfo.getBirthday(),
                    oldMemberInfo.getAdress(),
                    oldMemberInfo.getPhoneNumber(),
                    oldMemberInfo.getEmail(),
                    oldMemberInfo.getSignUpDate()
            );

            default -> {
                IO.println("Ugyldigt valg.");
                return;
            }
        }

        // Behold den eksisterende betalingsstatus og evt. discipliner
        newMembershipInfo.setPaid(oldMemberInfo.isPaid());
        if (oldMemberInfo instanceof CompetitiveSwimmer oldSwimmer
                && newMembershipInfo instanceof CompetitiveSwimmer newSwimmer) {
            for (String discipline : oldSwimmer.getDisciplines()) {
                newSwimmer.addDiscipline(discipline);
            }
        }

        int index = club.getMembers().indexOf(oldMemberInfo);
        club.getMembers().set(index, newMembershipInfo);

        FileSaver saver = new FileSaver();
        saver.saveMembers(club.getMembers(), "memberInfo.csv");

        IO.println("Den nye medlemstype er ændret.");
    }

    // SØG MEDLEM EFTER ID
    private void searchMemberById() {

        int id = readInt("Indtast medlemsnummer der søges efter: ");

        Member member = club.findMemberById(id);

        if (member != null) {
            IO.println("\nMedlem fundet:");
            IO.println(member);
        } else {
            IO.println("Fandt intet medlem med medlemsnummer: " + id);
        }
    }

    // VIS RESULTATER (MED MEDLEMSNAVN)
    private void seeAllResults() throws IOException {

        FileLoader loader = new FileLoader();

        List<Result> loadResults =
                loader.loadResults("swimmingResults.csv");

        for (Result result : loadResults) {
            printResultWithMemberName(result);
        }
    }

    // OPRET RESULTATER
    private void createResults() throws IOException {

        IO.println("Opret resultater for svømmeren");
        IO.println("1. Opret træningsresultat");
        IO.println("2. Opret konkurrenceresultat");

        int resultChoice = readInt("Vælg resultattypen: ");

        if (resultChoice >= 3) {
            IO.println("Indtast et gyldigt input");
        } else {

            int id = readInt("Indtast svømmerens medlemsnummer: ");

            Member member = club.findMemberById(id);

            if (member == null) {
                IO.println("Medlemmet findes ikke.");
                return;
            }

            IO.println("Medlemmet hvis tid du opretter: "
                    + member.getName());

            String disciplineName =
                    IO.readln("Indtast disciplinen: ");

            Discipline discipline = new Discipline(disciplineName);

            int distance = readInt("Indtast distancen: ");

            double resultTime = Double.parseDouble(
                    IO.readln("Indtast tiden i sekunder: ")
            );

            LocalDate resultDate =
                    readDate("Indtast datoen (yyyy-mm-dd): ");

            Result result;

            switch (resultChoice) {

                case 1 -> result = new TrainingResult(
                        id, resultTime, resultDate, discipline, distance
                );

                case 2 -> {

                    int placement = readInt("Indtast placering: ");
                    String event = IO.readln("Indtast stævnet: ");

                    result = new CompetitionResult(
                            id, resultTime, resultDate, discipline, distance,
                            placement, event
                    );
                }

                default -> {
                    IO.println("Ugyldigt valg.");
                    return;
                }
            }

            club.addResult(result);

            FileSaver saver = new FileSaver();
            saver.createResultsCsv(
                    club.getResults(), "swimmingResults.csv"
            );

            IO.println("Resultatet for "
                    + member.getName() + " er oprettet!");
            FileLoader loader = new FileLoader();
            List<Result> loadResults = loader.loadResults("swimmingResults.csv");
            for (Result r : loadResults) {
                printResultWithMemberName(r);
            }
        }
    }

    // HJÆLPEMETODE: UDSKRIV RESULTAT MED MEDLEMSNAVN + ID
    private void printResultWithMemberName(Result result) {
        Member member = club.findMemberById(result.getMemberId());
        String memberName = (member != null) ? member.getName() : "Ukendt medlem";

        IO.println(
                "\nMedlem: " + memberName + " (ID: " + result.getMemberId() + ")"
                        + "\nDisciplin: " + result.getDiscipline()
                        + "\nTid(s): " + result.getTime()
                        + "\nDistance(m): " + result.getDistance()
                        + "\n"
        );
    }

    // VIS EGET MEDLEMSKAB OG INFORMATION
    private void membership() {
        // Her vises eget medlemskab, info og status.
    }

    // LÆS ET HELTAL FRA BRUGEREN
    private int readInt(String prompt) {

        while (true) {
            try {
                String input = IO.readln(prompt).trim();
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {
                IO.println("Ugyldig indtastning. Indtast et helt tal.");
            }
        }
    }

    private void information() {
    }

    private void addMemberToATeam() throws IOException {

        int memberID = readInt("Indtast medlemsnummer på svømmeren: ");

        IO.println("\n--- Holdoversigt ---");
        List<Team> teams = club.getTeams();
        for (int i = 0; i < teams.size(); i++) {
            IO.println((i + 1) + ". " + teams.get(i).getTeamName());
        }

        int choice = readInt("Vælg et hold: ");
        if (choice < 1 || choice > teams.size()) {
            IO.println("Ugyldigt holdvalg.");
            return;
        }

        Team selectedTeam = teams.get(choice - 1);
        boolean success = club.addMemberToTeam(memberID, selectedTeam);
        if (!success) {
            IO.println("Medlemmet findes ikke eller er ikke konkurrencesvømmer.");
            return;
        }

        FileSaver saver = new FileSaver();
        saver.saveMembers(club.getMembers(), "memberInfo.csv");
        IO.println("Medlemmet er tilføjet til " + selectedTeam.getTeamName());
    }

    private void seeAllTeamsAndMembers() {
        IO.println("\nHold og medlemmer");
        List<Team> teams = club.getTeams();
        for(Team team : teams) {
            IO.println("\nHold: " + team.getTeamName() +" - "+ team.getTrainer());
            if(team.getMembers().isEmpty()){
                IO.println("Ingen medlemmer på holdet.");
            } else {
                for (Member member : team.getMembers()) {
                    IO.println("Medlemsnummer: " + member.getMemberID() + ", "+"Medlemsnavn: " + member.getName());
                }
            }
        }


    }


    // LÆS EN DATO
    private LocalDate readDate(String prompt) {

        while (true) {
            try {
                String input = IO.readln(prompt).trim();
                return LocalDate.parse(input);

            } catch (java.time.format.DateTimeParseException e) {
                IO.println("Ugyldig dato. Brug formatet yyyy-mm-dd.");
            }
        }
    }


    private void showTop5SwimmersOverview() throws IOException {
        // Sikrer at nyeste resultater fra fil er indlæst i club, hvis de er gemt i swimmingResults.csv
        FileLoader loader = new FileLoader();
        List<Result> loadedResults = loader.loadResults("swimmingResults.csv");
        club.getResults().clear();
        for (Result r : loadedResults) {
            club.addResult(r);
        }

        Map<String, Map<String, List<Club.TopSwimmerEntry>>> overview =
                club.getTop5SwimmersByDisciplineAndAgeGroup();

        IO.println("\n================ TOP 5 SVØMMERE PR. DISCIPLIN ================");

        for (var disciplineEntry : overview.entrySet()) {
            String discipline = disciplineEntry.getKey();
            String capitalDiscipline = discipline.substring(0, 1).toUpperCase() + discipline.substring(1);

            IO.println("\n--- Disciplin: " + capitalDiscipline + " ---");

            printAgeGroupTop5("Junior (< 18 år)", disciplineEntry.getValue().get("JUNIOR"));
            printAgeGroupTop5("Senior (18+ år)", disciplineEntry.getValue().get("SENIOR"));
        }
    }

    private void printAgeGroupTop5(String label, List<Club.TopSwimmerEntry> entries) {
        IO.println("  " + label + ":");
        if (entries == null || entries.isEmpty()) {
            IO.println("    Ingen registrerede tider.");
            return;
        }

        int rank = 1;
        for (Club.TopSwimmerEntry entry : entries) {
            IO.println("    " + rank + ". "
                    + entry.getMember().getName()
                    + " (ID: " + entry.getMember().getMemberID() + ")"
                    + " - Tid: " + entry.getBestResult().getTime() + " sek.");
            rank++;
        }
    }
    private void showFullLeaderboard() throws IOException {
        FileLoader loader = new FileLoader();
        List<Result> loadedResults = loader.loadResults("swimmingResults.csv");
        club.getResults().clear();
        for (Result r : loadedResults) {
            club.addResult(r);
        }

        String disciplineFilter = IO.readln("\nFiltrér på disciplin (eller skriv 'alle'): ").trim();
        IO.println("Filtrér på aldersgruppe:");
        IO.println("1. Alle");
        IO.println("2. Junior (< 18 år)");
        IO.println("3. Senior (18+ år)");
        int ageChoice = readInt("Vælg: ");

        String ageGroupFilter = switch (ageChoice) {
            case 2 -> "JUNIOR";
            case 3 -> "SENIOR";
            default -> "alle";
        };

        List<Club.LeaderboardEntry> leaderboard =
                club.getFullLeaderboard(disciplineFilter, ageGroupFilter);

        IO.println("\n==================== FULD LEADERBOARD ====================");
        if (leaderboard.isEmpty()) {
            IO.println("Ingen resultater matcher det valgte filter.");
            return;
        }

        for (Club.LeaderboardEntry entry : leaderboard) {
            Member m = entry.getMember();
            Result r = entry.getResult();

            String memberName = (m != null) ? m.getName() : "Ukendt medlem";
            String memberType = (m != null) ? m.getMembershipType() : "Ukendt";
            String ageInfo = (m != null) ? m.calculateAge() + " år" : "Ukendt alder";
            String paidInfo = (m != null) ? String.valueOf(m.isPaid()) : "Ukendt";

            StringBuilder details = new StringBuilder();
            details.append("#").append(entry.getRank())
                    .append(" | Tid: ").append(r.getTime()).append(" sek.")
                    .append(" | Medlem: ").append(memberName).append(" (ID: ").append(r.getMemberId()).append(")")
                    .append(" | Alder: ").append(ageInfo).append(" (").append(entry.getAgeGroup()).append(")")
                    .append(" | Type: ").append(memberType)
                    .append(" | Betalt: ").append(paidInfo)
                    .append(" | Disciplin: ").append(r.getDiscipline())
                    .append(" | Dato: ").append(r.getDate());

            if (r instanceof CompetitionResult comp) {
                details.append(" | Type: Konkurrence")
                        .append(" | Stævne: ").append(comp.getCompetitionName())
                        .append(" | Placering: ").append(comp.getPlacement());
            } else if (r instanceof TrainingResult) {
                details.append(" | Type: Træning");
            }

            IO.println(details);
        }
    }
}

