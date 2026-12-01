package created;

import java.util.ArrayList;
import provided.*;

public class OrIfNode implements JotlinTree {
    private final int depth;
    private final ExprNode expr;
    private final BodyNode body;

    private OrIfNode(int depth, ExprNode e, BodyNode b) {
        this.depth = depth;
        this.expr = e;
        this.body = b;
    }

    public static OrIfNode parse(ArrayList<JotlinToken> tokens) {
        int depth = 0;
        while (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.Indent) {
            tokens.remove(0);
            depth++;
        }
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expecting OrIf");
        }
        JotlinToken first = tokens.get(0);
        if (first.getTokenType() != TokenType.Keyword || !first.getToken().equals("OrIf")) {
            throw new IllegalArgumentException("Error on " + first + ": expected 'OrIf'");
        }
        tokens.remove(0);

        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.L_Bracket) {
            throw new IllegalArgumentException("Expecting left bracket");
        }
        tokens.remove(0);

        ExprNode expr = ExprNode.parse(tokens);

        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.R_Bracket) {
            throw new IllegalArgumentException("Expecting right bracket");
        }
        tokens.remove(0);

        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.LineEnd) {
            throw new IllegalArgumentException("Expecting end of line after OrIf condition");
        }
        while (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.LineEnd) {
            tokens.remove(0);
        }

        BodyNode body = BodyNode.parse(tokens, depth + 1);
        return new OrIfNode(depth, expr, body);
    }

    @Override
    public boolean validate() throws Exception {
        return depth >= 1
                && expr.validate()
                && "Boolean".equals(expr.getReturnType())
                && body.validate();
    }

    @Override
    public String convertToJava() {
        return "\t".repeat(depth) + "else if (" + expr.convertToJava() + ") {" + body.convertToJava()+ "\t".repeat(depth) + "}\n";
    }

    @Override
    public String convertToJotlin() {
        return "\t".repeat(depth) + "OrIf[" + expr.convertToJotlin() + "]\n" + body.convertToJotlin();
    }

    public boolean isReturnable() {
        return body.isReturnable();
    }
}
