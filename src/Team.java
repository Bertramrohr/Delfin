import java.util.ArrayList;
import java.util.List;

public class Team {
    private String type; // F.eks. "junior" eller "Senior"
    private Trainer trainer;
    private List<Member> members;
    public Team(String type, Trainer trainer) {
        this.type = type;
        this.trainer = trainer;
        members = new ArrayList<>();
    }

    public String getType() {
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
        return "Hold: " + getType() + " (Træner: " + (getTrainer() != null ? getTrainer().getName(): "Ingen") +
                "Medlemmer: " + getMembers()  + ")";
    }

    public void addMember(Member member) {
        if (member != null) {
            members.add(member);
        }
    }
}
