import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberService {

    private final Club club;
    private final MemberRepository repository;

    public MemberService(Club club, MemberRepository repository) {
        this.club = club;
        this.repository = repository;
    }

    public void createMember(Member member) throws Exception {
        if (member == null) {
            throw new IllegalArgumentException("Medlem må ikke være null.");
        }

        if (club.findMemberById(member.getMemberID()) != null) {
            throw new IllegalArgumentException("Medlemsnummer findes allerede.");
        }

        club.addMember(member);
        repository.saveAll(club.getMembers());
    }

    public void changePaymentStatus(int id, boolean paid) throws Exception {
        Member member = club.findMemberById(id);

        if (member == null) {
            throw new IllegalArgumentException("Medlem findes ikke.");
        }

        member.setPaid(paid);
        repository.saveAll(club.getMembers());
    }

    public List<Member> getMembersInArrears() {
        List<Member> result = new ArrayList<>();

        for (Member member : club.getMembers()) {
            if (!member.isPaid()) {
                result.add(member);
            }
        }

        return result;
    }

    public double calculateTotalFee() {
        double total = 0;

        for (Member member : club.getMembers()) {
            total += member.calculateFee();
        }

        return total;
    }

    public double calculateCollectedIncome() {
        double total = 0;

        for (Member member : club.getMembers()) {
            if (member.isPaid()) {
                total += member.calculateFee();
            }
        }

        return total;
    }

    public double calculateTotalArrears() {
        double total = 0;

        for (Member member : club.getMembers()) {
            total += member.getArrears();
        }

        return total;
    }

    public void changeMembershipType(int id, int choice) throws Exception {
        Member oldMember = club.findMemberById(id);

        if (oldMember == null) {
            throw new IllegalArgumentException("Medlem findes ikke.");
        }

        Member newMember = createMemberOfType(oldMember, choice);

        if (newMember == null) {
            throw new IllegalArgumentException("Ugyldig medlemstype.");
        }

        newMember.setPaid(oldMember.isPaid());

        if (oldMember.getTeam() != null) {
            oldMember.getTeam().removeMember(oldMember);
            newMember.setTeam(oldMember.getTeam());
            oldMember.getTeam().addMember(newMember);
        }

        if (oldMember instanceof CompetitiveSwimmer oldSwimmer
                && newMember instanceof CompetitiveSwimmer newSwimmer) {

            for (String discipline : oldSwimmer.getDisciplines()) {
                newSwimmer.addDiscipline(discipline);
            }
        }

        club.replaceMember(oldMember, newMember);
        repository.saveAll(club.getMembers());
    }

    private Member createMemberOfType(Member oldMember, int choice) {

        String name = oldMember.getName();
        int id = oldMember.getMemberID();
        LocalDate birthday = oldMember.getBirthday();
        String address = oldMember.getAddress();
        String phone = oldMember.getPhoneNumber();
        String email = oldMember.getEmail();
        LocalDate signUpDate = oldMember.getSignUpDate();

        return switch (choice) {
            case 1 -> new ActiveMember(name, id, birthday, address,
                    phone, email, signUpDate);
            case 2 -> new PassiveMember(name, id, birthday, address,
                    phone, email, signUpDate);
            case 3 -> new CompetitiveSwimmer(name, id, birthday, address,
                    phone, email, signUpDate);
            case 4 -> new Exerciser(name, id, birthday, address,
                    phone, email, signUpDate);
            default -> null;
        };
    }
}