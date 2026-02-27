import java.io.*;
import java.time.*;
import java.time.temporal.WeekFields;
import java.util.*;

public class Planner {
    private final Map<String, Subject> subjects = new HashMap<>();
    private final List<StudySession> sessions = new ArrayList<>();

    // ---------- Core actions ----------
    public boolean addSubject(String name, int targetHoursPerWeek) {
        String key = normalize(name);
        if (subjects.containsKey(key)) return false;
        subjects.put(key, new Subject(name.trim(), targetHoursPerWeek * 60));
        return true;
    }

    public boolean logSession(String subjectName, int minutes, LocalDate date) {
        String key = normalize(subjectName);
        if (!subjects.containsKey(key)) return false;
        if (minutes <= 0) return false;
        sessions.add(new StudySession(subjects.get(key).getName(), minutes, date));
        return true;
    }

    // ---------- Weekly analytics ----------
    public Map<String, Integer> studiedMinutesThisWeek(LocalDate anyDayInWeek) {
        Map<String, Integer> totals = new HashMap<>();
        LocalDate start = startOfWeek(anyDayInWeek);
        LocalDate end = start.plusDays(6);

        for (StudySession s : sessions) {
            if (!s.getDate().isBefore(start) && !s.getDate().isAfter(end)) {
                totals.put(s.getSubjectName(), totals.getOrDefault(s.getSubjectName(), 0) + s.getMinutes());
            }
        }
        return totals;
    }

    public String weeklyReport(LocalDate anyDayInWeek) {
        if (subjects.isEmpty()) return "No subjects yet. Add a subject first.\n";

        Map<String, Integer> studied = studiedMinutesThisWeek(anyDayInWeek);
        StringBuilder sb = new StringBuilder();

        LocalDate start = startOfWeek(anyDayInWeek);
        LocalDate end = start.plusDays(6);

        sb.append("=== Weekly Report (").append(start).append(" to ").append(end).append(") ===\n");

        double sumRatio = 0.0;
        int count = 0;

        for (Subject sub : subjects.values()) {
            int done = studied.getOrDefault(sub.getName(), 0);
            int target = sub.getTargetMinutesPerWeek();

            double ratio = target == 0 ? 0 : (double) done / target;
            if (ratio > 1.0) ratio = 1.0;

            sumRatio += ratio;
            count++;

            sb.append("- ").append(sub.getName()).append(": ")
              .append(formatMinutes(done)).append(" / ")
              .append(formatMinutes(target))
              .append(" (").append((int) Math.round(ratio * 100)).append("%)\n");
        }

        int score = (count == 0) ? 0 : (int) Math.round((sumRatio / count) * 100);
        sb.append("Productivity score: ").append(score).append("/100\n");
        sb.append("Suggestion: ").append(smartSuggestion(anyDayInWeek)).append("\n");

        return sb.toString();
    }

    public String smartSuggestion(LocalDate anyDayInWeek) {
        if (subjects.isEmpty()) return "Add subjects to get suggestions.";

        Map<String, Integer> studied = studiedMinutesThisWeek(anyDayInWeek);

        Subject worst = null;
        double worstRatio = Double.POSITIVE_INFINITY;

        for (Subject sub : subjects.values()) {
            int done = studied.getOrDefault(sub.getName(), 0);
            int target = sub.getTargetMinutesPerWeek();
            double ratio = target == 0 ? 1.0 : (double) done / target; // if target=0 treat as done
            if (ratio < worstRatio) {
                worstRatio = ratio;
                worst = sub;
            }
        }

        if (worst == null) return "No suggestion available.";
        if (worstRatio >= 1.0) return "All targets met ✅ Consider revision or rest.";
        return "Focus on: " + worst.getName() + " (lowest progress this week).";
    }

    // ---------- Save / Load ----------
    // Simple text format:
    // SUBJECT|name|targetMinutes
    // SESSION|subjectName|minutes|YYYY-MM-DD
    public void save(String filename) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            for (Subject s : subjects.values()) {
                out.println("SUBJECT|" + escape(s.getName()) + "|" + s.getTargetMinutesPerWeek());
            }
            for (StudySession ss : sessions) {
                out.println("SESSION|" + escape(ss.getSubjectName()) + "|" + ss.getMinutes() + "|" + ss.getDate());
            }
        }
    }

    public void load(String filename) throws IOException {
        subjects.clear();
        sessions.clear();

        File f = new File(filename);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 0) continue;

                if ("SUBJECT".equals(parts[0]) && parts.length == 3) {
                    String name = unescape(parts[1]);
                    int targetMinutes = Integer.parseInt(parts[2]);
                    subjects.put(normalize(name), new Subject(name, targetMinutes));
                } else if ("SESSION".equals(parts[0]) && parts.length == 4) {
                    String subjectName = unescape(parts[1]);
                    int minutes = Integer.parseInt(parts[2]);
                    LocalDate date = LocalDate.parse(parts[3]);
                    sessions.add(new StudySession(subjectName, minutes, date));
                }
            }
        }
    }

    // ---------- Helpers ----------
    private String normalize(String s) {
        return s.trim().toLowerCase();
    }

    private LocalDate startOfWeek(LocalDate date) {
        WeekFields wf = WeekFields.of(Locale.getDefault());
        return date.with(wf.dayOfWeek(), 1);
    }

    private String formatMinutes(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        return h + "h " + m + "m";
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|");
    }

    private String unescape(String s) {
        // minimal unescape: handle \| and \\ in order
        return s.replace("\\|", "|").replace("\\\\", "\\");
    }

    public Set<String> subjectNames() {
        Set<String> names = new TreeSet<>();
        for (Subject s : subjects.values()) names.add(s.getName());
        return names;
    }
    // Remove one subject (and also remove its sessions)
public boolean removeSubject(String subjectName) {
    String key = normalize(subjectName);
    Subject removed = subjects.remove(key);
    if (removed == null) return false;

    // remove all sessions belonging to that subject (by stored display name)
    String displayName = removed.getName();
    sessions.removeIf(s -> s.getSubjectName().equalsIgnoreCase(displayName));
    return true;
}

// Clear everything
public void clearAll() {
    subjects.clear();
    sessions.clear();
}
}