import java.time.LocalDate;

public abstract class Result {

    private final int memberId;
    private final double time;
    private final LocalDate date;
    private final Discipline discipline;
    private final int distance;

    public Result(int memberId, double time, LocalDate date,
                  Discipline discipline, int distance) {

        this.memberId = memberId;
        this.time = time;
        this.date = date;
        this.discipline = discipline;
        this.distance = distance;
    }

    public int getMemberId() {
        return memberId;
    }

    public double getTime() {
        return time;
    }

    public LocalDate getDate() {
        return date;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public int getDistance() {
        return distance;
    }

    public abstract String toCsv();
}