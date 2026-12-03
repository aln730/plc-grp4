package created;
import java.util.ArrayList;
import provided.*;


public class ExprNode implements JotlinTree{
    private JotlinTree node1;
    private JotlinTree op;
    private JotlinTree node2;


    public ExprNode(JotlinTree node1, JotlinTree op,JotlinTree node2) {
        this.node1 = node1;
        this.op = op;
        this.node2 = node2;
    }

    public static ExprNode parse(ArrayList<JotlinToken> tokens) {
        JotlinToken first = tokens.getFirst();
        //Checks if expression node is a string or a boolean
        if(first.getTokenType() == TokenType.String) {
            StringNode string = StringNode.parse(tokens);
            return new ExprNode(string, null, null); 
        }
        else if(first.getToken().equals("False") || first.getToken().equals("True")){
            BooleanNode bool = BooleanNode.parse(tokens);
            return new ExprNode(bool, null, null);
        }

        //If not a string or boolean, it must start with an operand
        JotlinTree op1 = null;
        try {
            op1 = OperandNode.parse(tokens);
        }
        catch(IllegalArgumentException e) {
            throw new IllegalArgumentException("Expression node expects at least one operand node if not boolean or string");
        }
        JotlinTree op = null;
        JotlinToken second = tokens.getFirst();
        if(second.getTokenType() == TokenType.RelOp) {
            op = RelOpNode.parse(tokens);
        }
        else if(second.getTokenType() == TokenType.MathOp) {
            op = MathOpNode.parse(tokens);
        }
        else {
            return new ExprNode(op1,null,null); 
        }
        JotlinTree op2 = null;
        try {
            op2 = OperandNode.parse(tokens);
        }
        catch(IllegalArgumentException e) {
            throw new IllegalArgumentException("Expression node with an operand and relop/mathop expects a final operand");
        }
        return new ExprNode(op1,op,op2);
    }

    @Override
    public String convertToJotlin() {
        if(node1 != null && node2 == null) {
            return node1.convertToJotlin();
        }
        else if (node1 != null && node2 != null) {
            return node1.convertToJotlin() + op.convertToJotlin() + node2.convertToJotlin();
        }
        return null;
    }

    @Override
    public String convertToJava() {
        if(node1 != null && node2 == null) {
            return node1.convertToJava();
        }
        else if (node1 != null && node2 != null) {
            return node1.convertToJava() + op.convertToJava() + node2.convertToJava();
        }
        return null;
    }

    @Override
    public boolean validate() throws Exception {
        if (node1 == null || !node1.validate()) {
            return false;
        }
        if(node1 instanceof StringNode s) {
            return s.validate() && node2 == null && op == null; 
        }
        if(node1 instanceof BooleanNode b) {
            return b.validate() && node2 == null && op == null;
        }
        if(node1 instanceof OperandNode op1) {
            if(node2 == null) {
                return op1.validate();
            }
            else if (node2 instanceof OperandNode op2){
                boolean opsValid = op1.validate() && op2.validate();
                if(opsValid) {
                    String type1 = op1.evaluateType();
                    String type2 = op2.evaluateType();
                    if (type1 == null || type2 == null || !type1.equals(type2)) {
                        return false;
                    }
                    if (op instanceof MathOpNode && !type1.equals("Integer") && !type1.equals("Double")) return false;
                    if (op instanceof MathOpNode &&
                        ((MathOpNode) op).getToken().equals("/")) {
                        String value = op2.evaluateValue();
                        if (value != null) {
                            try {
                                if (Double.parseDouble(value) == 0.0) {
                                    throw new IllegalArgumentException(
                                        "Division by zero"
                                    );
                                }
                            } catch (NumberFormatException e) {
                                return false;
                            }
                            return true;
                        }
                    }
                    else {
                        return op instanceof RelOpNode;
                    }    
                }
            }
        }
        return false;
    }

    public String evaluateValue() {
        if (node1 == null) {
            return null;
        }
        if (node2 == null) {
            if (node1 instanceof OperandNode) {
                return ((OperandNode) node1).evaluateValue();
            }

            return null;
        }
        if (!(op instanceof MathOpNode)) {
            return null;
        }

        OperandNode left = (OperandNode) node1;
        OperandNode right = (OperandNode) node2;
        String value1 = left.evaluateValue();
        String value2 = right.evaluateValue();

        if (value1 == null || value2 == null) {
            return null;
        }
        double a = Double.parseDouble(value1);
        double b = Double.parseDouble(value2);

        switch (((MathOpNode) op).getToken()) {
            case "+":
                return String.valueOf(a + b);
            case "-":
                return String.valueOf(a - b);
            case "*":
                return String.valueOf(a * b);
            case "/":
                if (b == 0.0) {
                    throw new ArithmeticException("Division by zero");
                }
                return String.valueOf(a / b);
            default:
                return null;
        }
    }

    public String getReturnType() {
        if (node1 == null) {
            return null;
        }
        if (op == null) {
            if (node1 instanceof StringNode) {
                return "String";
            }
            if (node1 instanceof BooleanNode) {
                return "Boolean";
            }
            return ((OperandNode) node1).evaluateType();
        }
        if (op instanceof RelOpNode) {
            return "Boolean";
        }
        return ((OperandNode) node1).evaluateType();
    }
}
