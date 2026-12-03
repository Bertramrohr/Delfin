import java.time.LocalDate;

public class CompetitionResult extends Result {
    private final int placement;
    private final String competitionName;

    public CompetitionResult(int memberId, double time,
                             LocalDate date, Discipline discipline,
                             int distance, int placement,
                             String competitionName) {

        super(memberId, time, date, discipline, distance);
        this.placement = placement;
        this.competitionName = competitionName;
    }

    public int getPlacement() {
        return placement;
    }

    public String getCompetitionName() {
        return competitionName;
    }

    @Override
    public String toCsv() {
        return getMemberId() + ",COMPETITION,"
                + getTime() + ","
                + getDate() + ","
                + getDiscipline().getName() + ","
                + getDistance() + ","
                + placement + ","
                + competitionName;
    }
}