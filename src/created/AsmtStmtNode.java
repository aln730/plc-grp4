package created;

import java.util.ArrayList;

import provided.*;


public class AsmtStmtNode implements JotlinTree {

    private final TabNode tabs;
    private final IdentifierNode id;
    private final ExprNode expr;
    private final KeywordNode className;
    private final ParamsNode params;

    private AsmtStmtNode(TabNode tabs, IdentifierNode id, ExprNode expr, KeywordNode className, ParamsNode params) {
        this.tabs = tabs;
        this.id = id;
        this.expr = expr;
        this.className = className;
        this.params = params;
    }

    public static AsmtStmtNode parse(ArrayList<JotlinToken> tokens) {
        TabNode tabs = TabNode.parse(tokens);

        IdentifierNode id = IdentifierNode.parse(tokens);

        JotlinToken assign = tokens.get(0);
        if (assign.getTokenType() != TokenType.Assign) {
            throw new IllegalArgumentException("Error on " + assign + ": expected '='");
        }
        tokens.remove(0);

        JotlinToken next = tokens.get(0);
        if (next.getTokenType() == TokenType.Keyword && next.getToken().equals("Create")) {
            tokens.remove(0);
            KeywordNode className = KeywordNode.parse(tokens);

            JotlinToken open = tokens.get(0);
            if (open.getTokenType() != TokenType.L_Bracket) {
                throw new IllegalArgumentException("Error on " + open + ": expected '['");
            }
            tokens.remove(0);

            ParamsNode params = null;
            if (tokens.get(0).getTokenType() != TokenType.R_Bracket) {
                params = ParamsNode.parse(tokens);
            }

            JotlinToken close = tokens.get(0);
            if (close.getTokenType() != TokenType.R_Bracket) {
                throw new IllegalArgumentException("Error on " + close + ": expected ']'");
            }
            tokens.remove(0);

            return new AsmtStmtNode(tabs, id, null, className, params);
        }

        ExprNode expr = ExprNode.parse(tokens);
        return new AsmtStmtNode(tabs, id, expr, null, null);
    }

    @Override
    public boolean validate() throws Exception {
        boolean valid = (tabs != null && id != null && expr != null && tabs.validate() && id.validate() && expr.validate()) || 
                (tabs != null & id != null && className != null && params != null && tabs.validate() && id.validate() && className.validate() && params.validate());
        if(SymbolTable.pass == 2 && valid) {
            String varType = id.getType();
            if (expr != null) {
                String exprType = expr.getReturnType();
                return varType == null || varType.equals(exprType)
                        || (SymbolTable.canDeferTypeMismatch(varType, exprType) && SymbolTable.pass == 2);
            }
            
            String created = className.getValue();
            if (varType != null && !varType.equals(created) || !SymbolTable.isKnownClass(varType)) {
                return false;   // a class we know about is assigned a different class
            }
            return constructorMatches(created);          
        }
        else {
            return valid;       
        }
    }

    private static boolean sameTypes(ArrayList<String> expected, ArrayList<String> given) {
        if (expected.size() != given.size()) {
            return false;
        }
        for (int i = 0; i < expected.size(); i++) {
            if (given.get(i) != null && !given.get(i).equals(expected.get(i))
                    && !SymbolTable.canDeferTypeMismatch(expected.get(i), given.get(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean constructorMatches(String created) {
        ArrayList<String> given = params == null ? new ArrayList<>() : params.getTypes();
        if (created.equals("List")) {
            return given.isEmpty();
        }
        if(SymbolTable.pass == 2 ) {
            if(!SymbolTable.isKnownClass(created)) {return false;}
            ArrayList<ArrayList<String>> constructors = SymbolTable.getConstructors(created);
            if (constructors.isEmpty()) {
                return given.isEmpty();
            }
            for (ArrayList<String> c : constructors) {
                if (sameTypes(c, given)) {
                    return true;
                 }
            }
            return false;
        }
        return true;
    }

    @Override
    public String convertToJava() {
        if (expr != null) {
            return tabs.convertToJava() + id.convertToJava() + " = " + expr.convertToJava() ;
        }
        String args = (params == null) ? "" : params.convertToJava();
        if (className != null && className.getValue().equals("List")) {
            return tabs.convertToJava() + id.convertToJava() + " = new " + "ArrayList" + "<>(" + args + ")";
        }
        return tabs.convertToJava() + id.convertToJava() + " = new " + className.convertToJava() + "(" + args + ")";
    }

    @Override
    public String convertToJotlin() {
        if (expr != null) {
            return tabs.convertToJotlin() + id.convertToJotlin() + " = " + expr.convertToJotlin();
        }
        String args = (params == null) ? "" : params.convertToJotlin();
        return tabs.convertToJotlin() + id.convertToJotlin() + " = Create " + className.convertToJotlin() + "[" + args + "]";
    }
}