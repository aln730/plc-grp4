package provided;

public class JotlinAnalyzer {

    public static boolean analyze(JotlinTree root){
        try {
            boolean valid  = root.validate();
            
            if (!valid){
                System.out.println("Failed semantic analysis.");
            }
            return valid;
        } catch (Exception e) {
            System.out.println("Compilation Error: " + e.getMessage());
            return false;
        }
    }
}
