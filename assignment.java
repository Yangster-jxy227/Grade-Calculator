/** One graded piece of work. earned or total is null when it isn't known yet, and the assignment is then not counted. */
public record assignment(String name, String category, Double earned, Double total) {

    public boolean isGraded(){
        return earned != null && total != null;
    }

    /** Percentage for this assignment alone, e.g. 88 out of 100 is 88.0. Only valid when isGraded(). */
    public double calculateRecordGrade(){
        return earned / total * 100;
    }
}
