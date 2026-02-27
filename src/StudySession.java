import java.time.LocalDate;

public class StudySession {
    private final String subjectName;
    private final int minutes;
    private final LocalDate date;

    public StudySession(String subjectName, int minutes, LocalDate date) {
        this.subjectName = subjectName;
        this.minutes = minutes;
        this.date = date;
    }

    public String getSubjectName() { return subjectName; }
    public int getMinutes() { return minutes; }
    public LocalDate getDate() { return date; }
}