import java.util.ArrayList;
import java.util.List;

public class Team {
    private final String type; // F.eks. "junior" eller "Senior"
    private final Trainer trainer;
    private final List<Member> members;

    public Team(String type, Trainer trainer) {
        this.type = type;
        this.trainer = trainer;
        members = new ArrayList<>();
    }

    public String getTeamName() {
        return type;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public List<Member> getMembers() {
        return members;
    }


    @Override
    public String toString() {
        return "Hold: " + getTeamName() + " (Træner: " + (getTrainer() != null ? getTrainer().getName() : "Ingen") + " Medlemmer: " + getMembers() + ")";
    }

    public void addMember(Member member) {
        if (member != null) {
            members.add(member);
        }
    }

}
