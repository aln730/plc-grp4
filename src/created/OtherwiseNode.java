package created;
import java.util.ArrayList;
import provided.*;


public class OtherwiseNode implements JotlinTree {
    private final int depth;
    private final BodyNode body;

    private OtherwiseNode(int depth, BodyNode body) {
        this.depth = depth;
        this.body = body;
    }

    public static OtherwiseNode parse(ArrayList<JotlinToken> tokens) {
        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.Indent) {
            throw new IllegalArgumentException("Expected indentation before Otherwise");
        }
        int depth = 0;
        while (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.Indent) {
            tokens.remove(0);
            depth++;
        }
        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.Keyword || !tokens.get(0).getToken().equals("Otherwise")) {
            throw new IllegalArgumentException("Expected Otherwise keyword");
        }
        tokens.remove(0);
        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.LineEnd) {
            throw new IllegalArgumentException("Expected newline after Otherwise");
        }
        while (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.LineEnd) {
            tokens.remove(0);
        }
        BodyNode body = BodyNode.parse(tokens, depth + 1);
        return new OtherwiseNode(depth, body);
    }

    @Override
    public boolean validate() throws Exception {
        if (body == null || depth <= 0) {
            return false;
        }
        SymbolTable.pushScope();
        try {
            return body.validate();
        } finally {
            SymbolTable.popScope();
        }
    }

    @Override
    public String convertToJava() {
        return "\t".repeat(depth) + "else {" + body.convertToJava() + "\t".repeat(depth) + "}\n";
    }

    @Override
    public String convertToJotlin() {
        return "\t".repeat(depth) + "Otherwise\n" + body.convertToJotlin();
    }

    public boolean isReturnable() {
        return body.isReturnable();
    }
}
