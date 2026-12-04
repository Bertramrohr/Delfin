import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CompetitiveSwimmer extends ActiveMember {

    private final List<String> disciplines;

    public CompetitiveSwimmer(String name, int memberID,
                              LocalDate birthday, String address,
                              String phoneNumber, String email,
                              LocalDate signUpDate) {

        super(name, memberID, birthday, address,
                phoneNumber, email, signUpDate);

        disciplines = new ArrayList<>();
    }

    @Override
    public String getMembershipType() {
        return "COMPETITIVE";
    }

    public List<String> getDisciplines() {
        return disciplines;
    }

    public void addDiscipline(String discipline) {
        if (discipline != null && !discipline.isBlank()
                && !disciplines.contains(discipline)) {
            disciplines.add(discipline);
        }
    }
}