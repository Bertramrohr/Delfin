import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberRepository {

    private final Path filePath;

    public MemberRepository(String fileName) {
        filePath = Path.of(fileName);
    }

    public List<Member> loadAll(List<Team> teams) throws IOException {

        List<Member> members = new ArrayList<>();

        if (!Files.exists(filePath)) {
            Files.createFile(filePath);
            return members;
        }

        List<String> lines = Files.readAllLines(filePath);

        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] fields = line.split(";", -1);

            if (fields.length < 8) {
                System.out.println("Ugyldig medlemslinje: " + lineNumber);
                continue;
            }

            try {
                String name = fields[0].trim();
                int id = Integer.parseInt(fields[1].trim());
                LocalDate birthday = LocalDate.parse(fields[2].trim());
                String address = fields[3].trim();
                String phone = fields[4].trim();
                String email = fields[5].trim();
                LocalDate signUpDate = LocalDate.parse(fields[6].trim());
                String type = fields[7].trim().toUpperCase();

                String disciplines = fields.length > 8
                        ? fields[8].trim() : "";

                boolean paid = fields.length > 9
                        && Boolean.parseBoolean(fields[9].trim());

                String teamName = fields.length > 10
                        ? fields[10].trim() : "";

                Member member = createMember(
                        type, name, id, birthday,
                        address, phone, email, signUpDate);

                if (member == null) {
                    System.out.println("Ukendt medlemstype: " + type);
                    continue;
                }

                member.setPaid(paid);

                if (member instanceof CompetitiveSwimmer swimmer) {
                    for (String discipline : disciplines.split(",")) {
                        swimmer.addDiscipline(discipline.trim());
                    }
                }

                for (Team team : teams) {
                    if (team.getTeamName().equalsIgnoreCase(teamName)) {
                        member.setTeam(team);
                        team.addMember(member);
                        break;
                    }
                }

                members.add(member);

            } catch (RuntimeException e) {
                System.out.println("Fejl på medlemslinje "
                        + lineNumber + ": " + e.getMessage());
            }
        }

        return members;
    }

    private Member createMember(
            String type, String name, int id,
            LocalDate birthday, String address,
            String phone, String email, LocalDate signUpDate) {

        return switch (type) {
            case "ACTIVE" -> new ActiveMember(name, id, birthday,
                    address, phone, email, signUpDate);
            case "PASSIVE" -> new PassiveMember(name, id, birthday,
                    address, phone, email, signUpDate);
            case "COMPETITIVE" -> new CompetitiveSwimmer(name, id, birthday,
                    address, phone, email, signUpDate);
            case "EXERCISER" -> new Exerciser(name, id, birthday,
                    address, phone, email, signUpDate);
            default -> null;
        };
    }

    public void saveAll(List<Member> members) throws IOException {

        List<String> lines = new ArrayList<>();

        for (Member member : members) {

            String disciplines = "";

            if (member instanceof CompetitiveSwimmer swimmer) {
                disciplines = String.join(",", swimmer.getDisciplines());
            }

            String teamName = member.getTeam() == null
                    ? "" : member.getTeam().getTeamName();

            lines.add(
                    member.getName() + "; "
                            + member.getMemberID() + "; "
                            + member.getBirthday() + "; "
                            + member.getAddress() + "; "
                            + member.getPhoneNumber() + "; "
                            + member.getEmail() + "; "
                            + member.getSignUpDate() + "; "
                            + member.getMembershipType() + "; "
                            + disciplines + "; "
                            + member.isPaid() + "; "
                            + teamName
            );
        }

        Files.write(filePath, lines);
    }
}