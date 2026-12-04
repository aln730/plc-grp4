package provided;

public class JotlinAnalyzer {

    public static boolean analyze(JotlinTree root){
        try {
            return root.validate();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}
