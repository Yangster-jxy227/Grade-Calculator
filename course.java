import java.util.HashMap;
import java.util.Map;
//import java.util.entrySet;

public class course{
    //record GradedItems(int grade, int weight) {} 
    //int[] gradeditems = new int[2];
    private final Map<String, int[]> items = new HashMap<>();
    

    public course(){
        addItem("Midterms", 0, 0);
        addItem("Quizzes", 0, 0);
        addItem("Code Assignments", 0, 0);
        addItem("Assignments", 0, 0);
        addItem("Attendence", 0, 0);
        addItem("Final", 0, 0);
    }

    public void addItem(String item_name, int grade, int weight){
        int[] gradeditems = {grade, weight};
        items.put(item_name, gradeditems);
    }
    
    public void assignWeight(String item, int newWeight){
        //int[] gradeGroup = items.get(item);
        //gradeGroup[1] = newWeight;
        items.get(item)[1] = newWeight;
    } 

    public void updateGrade(String item, int newGrade){
        //int[] gradeGroup = items.get(item);
        //gradeGroup[0] = newGrade;
        items.get(item)[0] = newGrade;
    }
    
    public int calculation(){
        int calc = 0;
        for (Map.Entry<String, int[]> entry : items.entrySet()) {
            grade = entry.getKey();
            weight = entry.getValue();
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


    public void display(){
        /*item.forEach((name, item) -> {
            if(item.weight > 0){
                System.out.println(name + " : " + item.grade + "% " + item.weight);
            }
        });*/
    }
}
