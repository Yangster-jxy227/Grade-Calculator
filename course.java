import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class course{
    private final String code;
    private final String name;
    // Category name -> percent of the overall course. null means the weight hasn't been set yet.
    private final Map<String, Double> weights = new LinkedHashMap<>();
    private final List<assignment> assignments = new ArrayList<>();

    public course(String code, String name){
        this.code = code;
        this.name = name;
    }

    public String getCode(){
        return code;
    }

    public String getName(){
        return name;
    }

    public Map<String, Double> getWeights(){
        return Collections.unmodifiableMap(weights);
    }

    public List<assignment> getAssignments(){
        return Collections.unmodifiableList(assignments);
    }

    /** Adds the category if it is new, otherwise changes its weight. */
    public void assignWeight(String category, Double weight){
        weights.put(category, weight);
    }

    public void addAssignment(assignment a){
        if (!weights.containsKey(a.category())) {
            throw new IllegalArgumentException("Unknown category \"" + a.category() + "\"");
        }
        assignments.add(a);
    }

    public void updateGrade(int index, Double earned, Double total){
        assignment old = assignments.get(index);
        assignments.set(index, new assignment(old.name(), old.category(), earned, total));
    }

    /** Points earned / points possible in a category, as a percent. null if nothing is graded. */
    public Double calculateTotalGradePercentage(String category){
        double earned = 0;
        double total = 0;
        for (assignment a : assignments) {
            if (a.category().equals(category) && a.isGraded()) {
                earned += a.earned();
                total += a.total();
            }
        }
        return total == 0 ? null : earned / total * 100;
    }

    /** Average of the assignment percentages in a category. null if nothing is graded. */
    public Double calculateAverage(String category){
        double sum = 0;
        int count = 0;
        for (assignment a : assignments) {
            if (a.category().equals(category) && a.isGraded()) {
                sum += a.calculateRecordGrade();
                count++;
            }
        }
        return count == 0 ? null : sum / count;
    }

    public boolean hasAllWeights(){
        return !weights.isEmpty() && !weights.containsValue(null);
    }

    public double totalWeight(){
        double sum = 0;
        for (Double weight : weights.values()) {
            if (weight != null) sum += weight;
        }
        return sum;
    }

    /** Grade counting only categories that have grades. null if weights are missing or nothing is graded. */
    public Double gradeSoFar(){
        if (!hasAllWeights()) return null;
        double gradedWeight = 0;
        for (String category : weights.keySet()) {
            if (calculateTotalGradePercentage(category) != null) gradedWeight += weights.get(category);
        }
        return gradedWeight == 0 ? null : weightedPoints() / gradedWeight * 100;
    }

    /** Grade out of the whole course, with ungraded categories counting as 0. null if weights are missing. */
    public Double overallGrade(){
        return hasAllWeights() ? weightedPoints() : null;
    }

    private double weightedPoints(){
        double sum = 0;
        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            Double grade = calculateTotalGradePercentage(entry.getKey());
            if (grade != null) sum += grade * entry.getValue() / 100;
        }
        return sum;
    }

    public void display(){
        System.out.println();
        System.out.println(code + (name.isEmpty() ? "" : " - " + name));
        System.out.println("  Grade so far:   " + percent(gradeSoFar()));
        System.out.println("  Overall grade:  " + percent(overallGrade()) + "  (ungraded categories count as 0)");
        if (!hasAllWeights()) {
            System.out.println("  ! Set every category's weight to see the course grade.");
        } else if (Math.abs(totalWeight() - 100) > 0.01) {
            System.out.printf("  ! Weights add up to %s, not 100.%n", number(totalWeight()));
        }

        System.out.println();
        System.out.printf("  %-28s %8s %9s %9s%n", "Category", "Weight", "Points", "Average");
        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            String category = entry.getKey();
            String weight = entry.getValue() == null ? "not set" : number(entry.getValue()) + "%";
            System.out.printf("  %-28s %8s %9s %9s%n", category, weight,
                    percent(calculateTotalGradePercentage(category)), percent(calculateAverage(category)));
        }

        System.out.println();
        for (int i = 0; i < assignments.size(); i++) {
            assignment a = assignments.get(i);
            System.out.printf("  %3d. %-36s %-24s %7s / %-7s %s%n", i + 1, a.name(), a.category(),
                    number(a.earned()), number(a.total()),
                    a.isGraded() ? percent(a.calculateRecordGrade()) : "not counted");
        }
    }

    public static String percent(Double value){
        return value == null ? "--" : String.format("%.2f%%", value);
    }

    /** 100.0 -> "100", 25.5 -> "25.5", null -> "-" */
    public static String number(Double value){
        if (value == null) return "-";
        return value == Math.rint(value) ? String.valueOf(value.longValue()) : value.toString();
    }
}
