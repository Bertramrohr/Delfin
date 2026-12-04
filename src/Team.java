import java.util.ArrayList;
import java.util.List;

public class Team {

    private final String type;
    private final Trainer trainer;
    private final List<Member> members;

    public Team(String type, Trainer trainer) {
        this.type = type;
        this.trainer = trainer;
        this.members = new ArrayList<>();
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

    public void addMember(Member member) {
        if (member != null && !members.contains(member)) {
            members.add(member);
        }
    }

    public void removeMember(Member member) {
        members.remove(member);
    }

    @Override
    public String toString() {
        return type + " - " + trainer.getName();
    }
}