package created;
import java.util.ArrayList;
import provided.*;


public class ExprNode implements JotlinTree{
    private JotlinTree neg1;
    private JotlinTree neg2;
    private JotlinTree node1;
    private JotlinTree op;
    private JotlinTree node2;


    public ExprNode(JotlinTree neg1, JotlinTree node1, JotlinTree op,JotlinTree node2, JotlinTree neg2) {
        this.neg1 = neg1;
        this.node1 = node1;
        this.op = op;
        this.neg2 = neg2;
        this.node2 = node2;
    }

    public static ExprNode parse(ArrayList<JotlinToken> tokens) {
        JotlinToken first = tokens.getFirst();
        JotlinTree negOp1 = null;
        JotlinTree negOp2 = null;
        //Checks if expression node is a string or a boolean
        if(first.getTokenType() == TokenType.String) {
            StringNode string = StringNode.parse(tokens);
            return new ExprNode(null,string, null, null, null); 
        }
        else if(first.getToken().equals("False") || first.getToken().equals("True")){
            BooleanNode bool = BooleanNode.parse(tokens);
            return new ExprNode(null, bool, null, null, null);
        }
        else if(first.getTokenType() == TokenType.MathOp && first.getToken().equals("-")) {
            negOp1 = MathOpNode.parse(tokens);
        }
        //If not a string or boolean, it must start with an operand
        JotlinTree op1 = null;
        try {
            op1 = OperandNode.parse(tokens);
        }
        catch(IllegalArgumentException e) {
            System.out.println(first.getToken());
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
            return new ExprNode(negOp1,op1,null,null,null); 
        }
        JotlinToken third = tokens.getFirst();
        if(third.getTokenType() == TokenType.MathOp && third.getToken().equals("-")) {
            negOp2 = MathOpNode.parse(tokens);
        }
        JotlinTree op2 = null;
        try {
            op2 = OperandNode.parse(tokens);
        }
        catch(IllegalArgumentException e) {
            throw new IllegalArgumentException("Expression node with an operand and relop/mathop expects a final operand");
        }
        return new ExprNode(negOp1,op1,op,op2,negOp2);
    }

    @Override
    public String convertToJotlin() {
        String jotlin = "";
        if(node1 != null && node2 == null) {
            jotlin += neg1 != null ? neg1.convertToJotlin(): "";
            jotlin += node1.convertToJotlin();
        }
        else if (node1 != null && node2 != null) {
            jotlin += neg1 != null ? neg1.convertToJotlin(): "";
            jotlin += node1.convertToJotlin() + op.convertToJotlin();
            jotlin += neg2 != null ? neg2.convertToJotlin(): "";
            jotlin += node2.convertToJotlin();
        }
        return jotlin;
    }

    @Override
    public String convertToJava() {
        String jotlin = "";
        if(node1 != null && node2 == null) {
            jotlin += neg1 != null ? neg1.convertToJava(): "";
            jotlin += node1.convertToJava();
        }
        else if (node1 != null && node2 != null) {
            jotlin += neg1 != null ? neg1.convertToJava(): "";
            jotlin += node1.convertToJava() + op.convertToJava();
            jotlin += neg2 != null ? neg2.convertToJava(): "";
            jotlin += node2.convertToJava();
        }
        return jotlin;
    }

    @Override
    public boolean validate() throws Exception {
        if(node1 == null) {
            return false;
        }
        if(node2 == null) {
            return node1.validate();
        }
        boolean valid = node1.validate() && op.validate() && node2.validate();          
        if(SymbolTable.pass != 1) {
            OperandNode op1 = (OperandNode) node1;
            OperandNode op2 = (OperandNode) node2;
            String type1 = op1.evaluateType();
            String type2 = op2.evaluateType();

            if (type1 == null || type2 == null) {
                return false;
            }

            if (!type1.equals(type2) && SymbolTable.pass == 2) {
                
                if (!(op instanceof RelOpNode &&
                        SymbolTable.canDeferTypeMismatch(type1, type2))) {
                    return false;
                }
            }

            if (op instanceof MathOpNode &&
                    (!type1.equals("Integer") && !type1.equals("Double"))) {
                return false;
            }
            if (op instanceof MathOpNode && ((MathOpNode) op).getToken().equals("/")) {
                String val = op2.evaluateValue();

                if (val != null) {
                    try {
                        if (Double.parseDouble(val) == 0.0) {
                            return false;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
            return true;            
        }
        return valid;
    }

    public String getReturnType() {
        if (node1 == null) {
            return null;
        } //could be issue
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