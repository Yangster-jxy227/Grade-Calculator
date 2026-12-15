package src;
public class cs_course extends course{
    
    public cs_course(){
        addItem("Midterms", 0, 0);
        addItem("Quizzes", 0, 0);
        addItem("Code Assignments", 0, 0);
        addItem("Assignments", 0, 0);
        addItem("Attendence", 0, 0);
        addItem("Final", 0, 0);
    }

    @Override 
    public int calculation(){
        return 0;
    }

    @Override 
    public double grade_calc(){
        return 0;
    }
}
