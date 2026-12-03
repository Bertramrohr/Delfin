import java.util.ArrayList;
import java.util.List;

public class Club {
    private final List<Member> members;
    private final List<Result> results;
    private final List<Team> teams;

    public Club() {
        members = new ArrayList<>();
        results = new ArrayList<>();
        teams = new ArrayList<>();

        createDefaultTeams();
    }

    private void createDefaultTeams() {
        teams.add(new Team("Frøerne (Under 18)", new Trainer("Signe")));
        teams.add(new Team("Hajerne (18-60)", new Trainer("Jacob")));
        teams.add(new Team("Delfinerne (Over 60)", new Trainer("Ulrik")));
    }

    public List<Member> getMembers() {
        return members;
    }

    public List<Result> getResults() {
        return results;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public void addMember(Member member) {
        if (member != null && findMemberById(member.getMemberID()) == null) {
            members.add(member);
        }
    }

    public void replaceMember(Member oldMember, Member newMember) {
        int index = members.indexOf(oldMember);

        if (index >= 0 && newMember != null) {
            members.set(index, newMember);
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

    public void addResult(Result result) {
        if (result != null) {
            results.add(result);
        }
    }

    public boolean addMemberToTeam(int memberID, Team team) {
        Member member = findMemberById(memberID);

        if (member == null || team == null || !(member instanceof CompetitiveSwimmer)) {
            return false;
        }

        if (member.getTeam() != null) { member.getTeam().removeMember(member);
        }

        member.setTeam(team);
        team.addMember(member);

        return true;
    }

    public void addTeam(Team team) {
        if (team != null) {
            teams.add(team);
        }
    }
}