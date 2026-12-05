package created;

import java.util.ArrayList;
import provided.*;


public class InstVarNode implements JotlinTree {

    private final AmodNode amod;
    private final KeywordNode type;
    private final IdNode id;
    private final NewLineNode nl;


    private InstVarNode(AmodNode amod, KeywordNode type, IdNode id,NewLineNode nl) {
        this.amod = amod;
        this.type = type;
        this.id = id;
        this.nl = nl;
    }

    public static InstVarNode parse(ArrayList<JotlinToken> tokens) {
        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.Indent) {
            throw new IllegalArgumentException("Syntax Error\nExpected one tab before instance variable.\n"
                + location(tokens));
        }
        tokens.remove(0);
        if (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.Indent) {
            throw new IllegalArgumentException("Syntax Error\nInstance variable must be indented exactly one tab.\n"
                + location(tokens));
        }

        AmodNode amod = AmodNode.parse(tokens);
        if (tokens.get(0).getToken().equals("Class")) {
            tokens.remove(0);
        }

        KeywordNode type = KeywordNode.parse(tokens);
        IdNode id = IdNode.parse(tokens);

        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.LineEnd) {
            throw new IllegalArgumentException("Syntax Error\nExpected a newline after instance variable.\n"
                + location(tokens));
        }
        NewLineNode nl = NewLineNode.parse(tokens);
        return new InstVarNode(amod, type, id,nl);
    }

    private static String location(ArrayList<JotlinToken> tokens) {
        return tokens.isEmpty() ? "" : tokens.get(0).getFileName() + ":" + tokens.get(0).getLineNumber();
    }

    @Override
    public boolean validate() throws Exception {
        if(SymbolTable.pass == 2) {
          if (!SymbolTable.isKnownClass(type.getValue())) {
            return false;
        }
        SymbolTable.declare(id.getId(), type.getValue(), amod.convertToJotlin());
        return true;
        }
        else {
            if (!amod.validate() || !type.validate() || !id.validate() || !nl.validate()) {
                return false;
            }
            SymbolTable.declare(id.getId(), type.getValue(),amod.convertToJotlin());
            return true;        
        }
    }

    @Override
    public String convertToJava() {
        return "\t" + amod.convertToJava() + " " + type.convertToJava() + " " + id.convertToJava() + ";" + nl.convertToJava();
    }

    @Override
    public String convertToJotlin() {
        return "\t" + amod.convertToJotlin() + " " + type.convertToJotlin() + " " + id.convertToJotlin() + nl.convertToJotlin();
    }
}
