import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.stream.Stream;

public class grade_calculator{
    private static final Path FOLDER = Path.of("courses");
    private static final Map<Path, course> courses = new TreeMap<>();
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
        Files.createDirectories(FOLDER);
        loadCourses();
        displaySummary();
        try {
            while (menu()) { }
        } catch (NoSuchElementException e) {
            // Input was closed. Every change is already saved.
        }
    }

    private static void loadCourses() throws IOException {
        List<Path> files;
        try (Stream<Path> found = Files.list(FOLDER)) {
            files = found.filter(p -> p.toString().endsWith(".txt")).sorted().toList();
        }
        for (Path file : files) {
            try {
                courses.put(file, read_file.load(file));
            } catch (IOException e) {
                System.out.println("Skipped " + e.getMessage());
            }
        }
    }

    private static void displaySummary(){
        System.out.println();
        System.out.printf("%-10s %14s %14s%n", "Course", "Grade so far", "Overall");
        for (course c : courses.values()) {
            System.out.printf("%-10s %14s %14s%s%n", c.getCode(), course.percent(c.gradeSoFar()),
                    course.percent(c.overallGrade()), c.hasAllWeights() ? "" : "   weights not set");
        }
    }

    private static boolean menu(){
        System.out.println();
        System.out.println("1) All courses   2) View course   3) Add assignment   4) Change a grade");
        System.out.println("5) Set weights   6) New course    0) Quit");
        try {
            switch (ask("Choose: ")) {
                case "1" -> displaySummary();
                case "2" -> courses.get(chooseCourse()).display();
                case "3" -> addAssignment();
                case "4" -> changeGrade();
                case "5" -> setWeights();
                case "6" -> newCourse();
                case "0" -> { return false; }
                default -> System.out.println("Please enter a number from the menu.");
            }
        } catch (IllegalArgumentException | IOException e) {
            System.out.println("Problem: " + e.getMessage());
        }
        return true;
    }

    private static void addAssignment() throws IOException {
        Path file = chooseCourse();
        course c = courses.get(file);
        List<String> categories = new ArrayList<>(c.getWeights().keySet());
        if (categories.isEmpty()) throw new IllegalArgumentException("set this course's weights first");
        String name = askRequired("Assignment name: ");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + categories.get(i));
        }
        String category = categories.get(chooseNumber("Category number: ", categories.size()));
        Double earned = read_file.parseNumber(ask("Points earned (- if not graded): "));
        Double total = read_file.parseTotal(ask("Points possible: "));
        c.addAssignment(new assignment(name, category, earned, total));
        save(file);
    }

    private static void changeGrade() throws IOException {
        Path file = chooseCourse();
        course c = courses.get(file);
        if (c.getAssignments().isEmpty()) throw new IllegalArgumentException("this course has no assignments");
        c.display();
        int index = chooseNumber("Assignment number: ", c.getAssignments().size());
        Double earned = read_file.parseNumber(ask("Points earned (- if not graded): "));
        Double total = read_file.parseTotal(ask("Points possible: "));
        c.updateGrade(index, earned, total);
        save(file);
    }

    private static void setWeights() throws IOException {
        Path file = chooseCourse();
        course c = courses.get(file);
        // Collect every answer before applying any, so a typo can't leave half the weights changed.
        Map<String, Double> changes = new LinkedHashMap<>();
        System.out.println("Enter each weight as a percent of the course. Press Enter to keep the current one.");
        for (Map.Entry<String, Double> entry : c.getWeights().entrySet()) {
            String answer = ask("  " + entry.getKey() + " [" + course.number(entry.getValue()) + "]: ");
            if (!answer.isEmpty()) changes.put(entry.getKey(), read_file.parseNumber(answer));
        }
        while (true) {
            String category = ask("New category (Enter to finish): ");
            if (category.isEmpty()) break;
            if (category.contains(",")) throw new IllegalArgumentException("category names can't contain commas");
            changes.put(category, read_file.parseNumber(ask("  Weight: ")));
        }
        changes.forEach(c::assignWeight);
        save(file);
        c.display();
    }

    private static void newCourse() throws IOException {
        String code = askRequired("Course code (e.g. CSE303): ");
        if (!code.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("use only letters, numbers, - and _ in the code");
        }
        Path file = FOLDER.resolve(code + ".txt");
        if (Files.exists(file)) throw new IllegalArgumentException(file + " already exists");
        courses.put(file, new course(code, ask("Course name: ")));
        save(file);
        System.out.println("Use \"Set weights\" to add its categories.");
    }

    private static void save(Path file) throws IOException {
        try {
            read_file.save(courses.get(file), file);
        } catch (IOException e) {
            throw new IOException("could not save " + file + " (the change will be lost when you quit): " + e.getMessage());
        }
        System.out.println("Saved " + file);
    }

    private static Path chooseCourse(){
        if (courses.isEmpty()) throw new IllegalArgumentException("there are no courses yet");
        String code = ask("Course code: ");
        for (Map.Entry<Path, course> entry : courses.entrySet()) {
            if (entry.getValue().getCode().equalsIgnoreCase(code)) return entry.getKey();
        }
        throw new IllegalArgumentException("no course called \"" + code + "\"");
    }

    /** Asks for a number from 1 to max and returns it as an index from 0. */
    private static int chooseNumber(String prompt, int max){
        String answer = ask(prompt);
        if (!answer.matches("\\d{1,6}") || Integer.parseInt(answer) < 1 || Integer.parseInt(answer) > max) {
            throw new IllegalArgumentException("expected a number from 1 to " + max);
        }
        return Integer.parseInt(answer) - 1;
    }

    private static String askRequired(String prompt){
        String answer = ask(prompt);
        if (answer.isEmpty()) throw new IllegalArgumentException("this can't be blank");
        return answer;
    }

    private static String ask(String prompt){
        System.out.print(prompt);
        return input.nextLine().strip();
    }
}
