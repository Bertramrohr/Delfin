import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Club {
    private List<Member> members;
    private List<Result> results;
    private List<Team> teams;

    public Club() {
        members = new ArrayList<>();
        results = new ArrayList<>();
        teams = new ArrayList<>();

        teams.add(new Team("Frøerne (Under 18)", null));
        teams.add(new Team("Hajerne (Under 60)(", null));
        teams.add(new Team("delfinerne (Over 60)", null));

        FileLoader fileLoader = new FileLoader();

//        try {
//            teams = fileLoader.loadTeams("teams.csv");
//        } catch (IOException e) {
//            IO.println("Kunne ikke læse teams: " + e.getMessage());
//        }

        try {
            members = fileLoader.loadMembers("memberInfo.csv", teams);
        } catch (IOException e) {
            IO.println("Kunne ikke indlæse medlemmer: " + e.getMessage());
        }

        results = new ArrayList<>();

        try {
            results = fileLoader.loadResults("swimmingResults.csv");
        } catch (IOException e) {
            IO.println("Kunne ikke indlæse resultater: " + e.getMessage());
        }
    }


    public List<Member> getMembers() {
        return members;
    }

    public void addMember(Member member) {
        if (member != null) {
            members.add(member);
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

    // Samlet forventet årlig indkomst fra alle medlemmer
    public double calculateTotalFee() {
        double total = 0;

        for (Member member : members) {
            total += member.calculateFee();
        }

        return total;
    }

    // Samlet faktisk indbetalt kontingent
    public double calculateCollectedIncome() {
        double total = 0;

        for (Member member : members) {
            if (member.isPaid()) {
                total += member.calculateFee();
            }
        }

        return total;
    }

    // Samlet restanceværdi
    public double calculateTotalArrears() {
        double total = 0;

        for (Member member : members) {
            total += member.getArrears();
        }

        return total;
    }

    // Find alle medlemmer, der ikke har betalt
    public List<Member> getMembersInArrears() {
        List<Member> membersInArrears = new ArrayList<>();

        for (Member member : members) {
            if (!member.isPaid()) {
                membersInArrears.add(member);
            }
        }

        return membersInArrears;
    }

    public void addResult(Result result) {
        results.add(result);
    }

    public List<Result> getResults() {
        return results;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public void addToTeam(Team team){
        teams.add(team);
    }

    public boolean addMemberToTeam(int memberID, Team team) {

        Member member = findMemberById(memberID);

        if (member == null || team == null) {
            return false;
        }

        if (!(member instanceof CompetitiveSwimmer)) {
            return false;
        }

        if (member.getTeam() != null) {
            member.getTeam().getMembers().remove(member);
        }

        member.setTeam(team);
        team.addMember(member);

        return true;
    }


    }