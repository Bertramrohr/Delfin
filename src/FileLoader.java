
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FileLoader {

    public List<Member> loadMembers(String memberInfo, List<Team> teams)
            {

        List<Member> members = new ArrayList<>();
        Path path = Path.of(memberInfo);

        try (BufferedReader reader = Files.newBufferedReader(path)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                try {
                    String[] fields = line.split(";", -1);

                    if (fields.length < 8 || fields.length > 11) {
                        IO.println("Ugyldigt antal felter på linje "
                                + lineNumber);
                        continue;
                    }

                    String name = fields[0].trim();
                    int memberID = Integer.parseInt(fields[1].trim());
                    LocalDate birthday = LocalDate.parse(fields[2].trim());
                    String address = fields[3].trim();
                    String phoneNumber = fields[4].trim();
                    String email = fields[5].trim();
                    LocalDate signUpDate = LocalDate.parse(fields[6].trim());

                    String membershipType =
                            fields[7].trim().toUpperCase();

                    // ekstra oplysninger for ikke alm. medlem
                    String disciplines = fields.length > 8
                            ? fields[8].trim() : "";

                    boolean paid = fields.length > 9
                            && Boolean.parseBoolean(fields[9].trim());

                    String teamName = fields.length > 10
                            ? fields[10].trim() : "";

                    Team team = findTeam(teamName, teams);

                    Member member;

                    switch (membershipType) {

                        case "PASSIVE" -> member = new PassiveMember(
                                name, memberID, birthday, address,
                                phoneNumber, email, signUpDate
                        );

                        case "ACTIVE" -> member = new ActiveMember(
                                name, memberID, birthday, address,
                                phoneNumber, email, signUpDate
                        );

                        case "COMPETITIVE" -> member = new CompetitiveSwimmer(
                                name, memberID, birthday, address,
                                phoneNumber, email, signUpDate
                        );

                        case "EXERCISER" -> member = new Exerciser(
                                name, memberID, birthday, address,
                                phoneNumber, email, signUpDate
                        );

                        default -> {
                            IO.println("Ukendt medlemstype på linje "
                                    + lineNumber + ": " + membershipType);
                            continue;
                        }
                    }

                    member.setPaid(paid);

                    if (team != null) {
                        member.setTeam(team);
                        team.addMember(member);
                    }

                    if (member instanceof CompetitiveSwimmer swimmer
                            && !disciplines.isBlank()) {

                        String[] disciplineArray = disciplines.split(",");

                        for (String discipline : disciplineArray) {
                            if (!discipline.trim().isEmpty()) {
                                swimmer.addDiscipline(discipline.trim());
                            }
                        }
                    }

                    members.add(member);

                } catch (NumberFormatException
                         | java.time.DateTimeException e) {

                    IO.println("Ugyldige medlemsdata på linje "
                            + lineNumber + ". Linjen springes over.");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

                return members;
    }


    private Team findTeam(String teamName, List<Team> teams) {

        if (teamName.isBlank()) {
            return null;
        }

        for (Team team : teams) {
            if (team.getTeamName().equalsIgnoreCase(teamName)) {
                return team;
            }
        }

        return null;
    }


    // Indlæser svømmeresultater
    public List<Result> loadResults(String swimmingResults)
            {

        List<Result> results = new ArrayList<>();
        Path path = Path.of(swimmingResults);

        try (BufferedReader reader = Files.newBufferedReader(path)) {

            // Spring CSV-headeren over
            reader.readLine();

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                int memberId = Integer.parseInt(fields[0].trim());
                String type = fields[1].trim();
                double time = Double.parseDouble(fields[2].trim());
                LocalDate date = LocalDate.parse(fields[3].trim());
                String disciplineName = fields[4].trim();
                int distance = Integer.parseInt(fields[5].trim());

                Discipline discipline = new Discipline(disciplineName);

                if (type.equals("TRAINING")) {

                    results.add(new TrainingResult(
                            memberId, time, date, discipline, distance
                    ));

                } else if (type.equals("COMPETITION")) {

                    int placement = Integer.parseInt(fields[6].trim());
                    String competitionName = fields[7].trim();

                    results.add(new CompetitionResult(
                            memberId, time, date, discipline, distance,
                            placement, competitionName
                    ));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

                return results;
    }
    public List<Result> loadResultsByMemberId(String swimmingResults, int targetMemberId)
            {

        List<Result> allResults = loadResults(swimmingResults);
        List<Result> memberResults = new ArrayList<>();

        for (Result result : allResults) {
            if (result.getMemberId() == targetMemberId) {
                memberResults.add(result);
            }
        }

        memberResults.sort(Comparator.comparingDouble(Result::getTime));
        return memberResults;
    }
}
