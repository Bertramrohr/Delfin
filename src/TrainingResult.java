import java.time.LocalDate;

public class TrainingResult extends Result {
    public TrainingResult(int memberId, double time, LocalDate date, Discipline discipline, int distance) {
        super(memberId, time, date, discipline, distance);
    }

    @Override
    public String toCsv() {
        return getMemberId() + "," +
                "TRAINING" + "," +
                getTime() + "," +
                getDate() + "," +
                getDiscipline().getName() + "," +
                getDistance() + "," +
                "," +
                "";
    }
}


