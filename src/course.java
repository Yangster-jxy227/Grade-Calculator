package src;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
//import read_file;
//import java.util.entrySet;

public class course{
    //record GradedItems(int grade, int weight) {} 
    //int[] gradeditems = new int[2];
    private record GradedRecords(String name, String itemName, int grade, int total) {};

    private final Map<String, int[]> items = new HashMap<>(); 
    private List<GradedRecords> gradedRecordsList = new ArrayList<>();
    
    //Constructor for course class, adds all the graded items to the map with default values of 0 for grade and weight
    public course(){
        addItem("Midterms", 0, 0);
        addItem("Quizzes", 0, 0);
        addItem("Code Assignments", 0, 0);
        addItem("Assignments", 0, 0);
        addItem("Attendence", 0, 0);
        addItem("Final", 0, 0);
    }

    /**
     * Adds a graded item to the map with its grade and weight
     * @param item_name
     * @param grade
     * @param weight
     */
    public void addItem(String item_name, int grade, int weight){
        int[] gradeditems = {grade, weight};
        items.put(item_name, gradeditems);
    }
    
    /**
     * Updates the weight of a specified graded item in the map
     * @param item
     * @param newWeight
     */
    public void assignWeight(String item, int newWeight){
        //int[] gradeGroup = items.get(item);
        //gradeGroup[1] = newWeight;
        items.get(item)[1] = newWeight;
    } 

    /**
     * Updates the grade of a specified graded item in the map
     * @param item
     * @param newGrade
     */
    public void updateGrade(String item, int newGrade){
        //int[] gradeGroup = items.get(item);
        //gradeGroup[0] = newGrade;
        items.get(item)[0] = newGrade;
    }
    
    /**
     * Calculates the grade for a specified graded item based on its grade and weight
     * @param item
     * @return
     */
    public int calculateRecordGrade(String item){
        int[] gradeGroup = items.get(item);
        int grade = gradeGroup[0];
        int weight = gradeGroup[1];
        return (grade * weight) / 100;
    }

    /**
     * Calculates the overall grade for the course based on all graded items and their weights
     * @return
     */
    public int calculateOverallGrade(){
        int calc = 0;
        for (Map.Entry<String, int[]> entry : items.entrySet()) {
            int grade = entry.getKey();
            int weight = entry.getValue();
        }
        return calc;

        /*items.forEach((name, item) -> {
            int calc = 0;
            if(items.get(item)[1] > 0){
                //System.out.println(name + " : " + item.grade + "% " + item.weight);
                calc += 0;
            }
            return calc;
        });*/
        
    }

    public double grade_calc(){
        return 0.0;
    }

    public void addCurve(){

    }


    public void display(){
        /*item.forEach((name, item) -> {
            if(item.weight > 0){
                System.out.println(name + " : " + item.grade + "% " + item.weight);
            }
        });*/
    }
}
