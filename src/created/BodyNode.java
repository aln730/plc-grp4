package created;
import java.util.ArrayList;
import provided.*;

public class BodyNode implements JotlinTree {
    private final ArrayList<BodyStmtNode> statements;
    private final ReturnNode returnNode;
    private final TabNode tabs;
    private static int depth;

    private BodyNode(ArrayList<BodyStmtNode> statements, ReturnNode returnNode, TabNode tabs) {
        this.statements = statements;
        this.returnNode = returnNode;
        this.tabs = tabs;
    }

    public static BodyNode parse(ArrayList<JotlinToken> tokens) {
        return parse(tokens, 0);
    }

    public static BodyNode parse(ArrayList<JotlinToken> tokens, int minDepth) {
        ArrayList<BodyStmtNode> statements = new ArrayList<>();
        depth = minDepth;
        skipBlankLines(tokens);
        while (skipTabs(tokens) >= minDepth && nextIsBodyStmt(tokens)) {
            statements.add(BodyStmtNode.parse(tokens));
            skipBlankLines(tokens);
        }
        ReturnNode returnNode = null;
        TabNode tabs = null;
        if (skipTabs(tokens) >= minDepth && nextIsReturn(tokens)) {
            tabs = TabNode.parse(tokens);
            returnNode = ReturnNode.parse(tokens);
            skipBlankLines(tokens);
        }
        return new BodyNode(statements, returnNode,tabs);
    }

    private static void skipBlankLines(ArrayList<JotlinToken> t) {
        while (!t.isEmpty() && t.get(0).getTokenType() == TokenType.LineEnd) {
            t.remove(0);
        }
    }

    private static int skipTabs(ArrayList<JotlinToken> t) {
        int i = 0;
        while (i < t.size() && t.get(i).getTokenType() == TokenType.Indent) {
            i++;
        }
        return i;
    }

    private static boolean nextIsBodyStmt(ArrayList<JotlinToken> t) {
        int i = skipTabs(t);
        if (i >= t.size()) {
            return false;
        }
        JotlinToken x = t.get(i);
        return x.getTokenType() == TokenType.FC_Header
                || x.getTokenType() == TokenType.Id
                || (x.getTokenType() == TokenType.Keyword && i + 1 < t.size()
                    && t.get(i + 1).getTokenType() == TokenType.Dot)
                    || (x.getToken().equals("If") || x.getToken().equals("While"));
    }

    private static boolean nextIsReturn(ArrayList<JotlinToken> t) {
        int i = skipTabs(t);
        return i < t.size() && t.get(i).getTokenType() == TokenType.L_Arrow;
    }

    public String getReturnType() {
        return returnNode == null ? null : returnNode.getReturnType();
    }
    
    @Override
    public boolean validate() throws Exception {
        for (BodyStmtNode statement : statements) {
            if (statement == null || !statement.validate()) {
                return false;
            }
        }
        return returnNode == null || returnNode.validate();
    }

    @Override
    public String convertToJava() {
        StringBuilder result = new StringBuilder();
        result.append("\n");
        for (BodyStmtNode statement : statements) {
            // result.append("\t");
            result.append(statement.convertToJava());
            // result.append("    ")
            //       .append(statement.convertToJava());
                //   .append("\n");
        }
        if (returnNode != null) {
            result.append("\t".repeat(depth));
            result.append(returnNode.convertToJava());
        }
        // if(tabs != null) {
        //         result.append(tabs.convertToJava());
        // }
        // result.append("\t".repeat(depth));
        //  result.append("}");
        return result.toString();
    }

    @Override
    public String convertToJotlin() {
        StringBuilder result = new StringBuilder();
        for (BodyStmtNode statement : statements) {
            result.append("\t".repeat(depth));
            result.append(statement.convertToJotlin());
        }
        if (returnNode != null) {
            result.append("\t".repeat(depth));
            if(tabs != null) {
                result.append(tabs.convertToJotlin());
            }
            result.append(returnNode.convertToJotlin());
        }
        return result.toString();
    }

    public boolean isReturnable() {
        if (returnNode != null && returnNode.hasReturn()) {
            return true;
        }
        for (BodyStmtNode s : statements) {
            if (s != null && s.isReturnable()) {
                return true;
            }
        }
        return false;
    }
}