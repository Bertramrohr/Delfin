import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ResultRepository {

    private final Path filePath;

    private static final String HEADER =
            "medlemsId,type,time,date,disciplin,distance,placement,event";

    public ResultRepository(String fileName) {
        filePath = Path.of(fileName);
    }

    public List<Result> loadAll() throws IOException {

        List<Result> results = new ArrayList<>();

        if (!Files.exists(filePath)) {
            Files.writeString(filePath, HEADER + System.lineSeparator());
            return results;
        }

        List<String> lines = Files.readAllLines(filePath);

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            String[] fields = line.split(",", -1);

            if (fields.length != 8) {
                System.out.println("Ugyldig resultatlinje: " + (i + 1));
                continue;
            }

            try {
                int memberId = Integer.parseInt(fields[0].trim());
                String type = fields[1].trim();
                double time = Double.parseDouble(fields[2].trim());
                LocalDate date = LocalDate.parse(fields[3].trim());
                Discipline discipline = new Discipline(fields[4].trim());
                int distance = Integer.parseInt(fields[5].trim());

                if (type.equalsIgnoreCase("TRAINING")) {
                    results.add(new TrainingResult(
                            memberId, time, date, discipline, distance));
                } else if (type.equalsIgnoreCase("COMPETITION")) {
                    int placement = Integer.parseInt(fields[6].trim());
                    String event = fields[7].trim();

                    results.add(new CompetitionResult(
                            memberId, time, date, discipline,
                            distance, placement, event));
                }

            } catch (RuntimeException e) {
                System.out.println("Fejl i resultatlinje "
                        + (i + 1) + ": " + e.getMessage());
            }
        }

        return results;
    }

    public void saveAll(List<Result> results) throws IOException {

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (Result result : results) {
            lines.add(result.toCsv());
        }

        Files.write(filePath, lines);
    }
}