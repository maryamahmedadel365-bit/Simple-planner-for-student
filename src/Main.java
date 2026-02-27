import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "planner_data.txt";

    public static void main(String[] args) {
        Planner planner = new Planner();

        try {
            planner.load(DATA_FILE);
        } catch (Exception e) {
            System.out.println("Could not load data: " + e.getMessage());
        }

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Smart Study Planner ===");
            System.out.println("1) Add subject");
            System.out.println("2) Log study session");
            System.out.println("3) Weekly report (this week)");
            System.out.println("4) Smart suggestion (today)");
            System.out.println("5) List subjects");
            System.out.println("0) Save & Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    System.out.print("Subject name: ");
                    String name = sc.nextLine();

                    System.out.print("Target hours per week (e.g., 5): ");
                    int hours = readInt(sc);

                    boolean ok = planner.addSubject(name, hours);
                    System.out.println(ok ? "Added ✅" : "Subject already exists ❌");
                }
                case "2" -> {
                    System.out.print("Subject name: ");
                    String name = sc.nextLine();

                    System.out.print("Minutes studied: ");
                    int minutes = readInt(sc);

                    System.out.print("Date (YYYY-MM-DD) or blank for today: ");
                    String dateStr = sc.nextLine().trim();
                    LocalDate date = dateStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dateStr);

                    boolean ok = planner.logSession(name, minutes, date);
                    System.out.println(ok ? "Session logged ✅" : "Failed ❌ (check subject name/minutes)");
                }
                case "3" -> {
                    System.out.println(planner.weeklyReport(LocalDate.now()));
                }
                case "4" -> {
                    System.out.println(planner.smartSuggestion(LocalDate.now()));
                }
                case "5" -> {
                    System.out.println("Subjects:");
                    for (String s : planner.subjectNames()) System.out.println("- " + s);
                }
                case "0" -> {
                    try {
                        planner.save(DATA_FILE);
                        System.out.println("Saved ✅ Goodbye!");
                    } catch (Exception e) {
                        System.out.println("Save failed: " + e.getMessage());
                    }
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static int readInt(Scanner sc) {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }
}