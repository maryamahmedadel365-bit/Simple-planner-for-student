public class Subject {
    private final String name;
    private final int targetMinutesPerWeek;

    public Subject(String name, int targetMinutesPerWeek) {
        this.name = name;
        this.targetMinutesPerWeek = targetMinutesPerWeek;
    }
    public String getName() {
        return name;
    }
    public int getTargetMinutesPerWeek() {
        return targetMinutesPerWeek;
    }

}