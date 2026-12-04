package created;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import provided.*;

public class IncludeNode implements JotlinTree {
    private final JotlinToken id;
    private NewLineNode nl;

    private IncludeNode(JotlinToken id, NewLineNode nl) {
        this.id = id;
        this.nl = nl;
    }

    public static IncludeNode parse(ArrayList<JotlinToken> tokens) {
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expected Include keyword");
        }
        JotlinToken first = tokens.get(0);
        if (first.getTokenType() != TokenType.Keyword || !first.getToken().equals("Include")) {
            throw new IllegalArgumentException("Expected 'Include'");
        }
        tokens.remove(0);
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expected identifier after Include");
        }
        first = tokens.get(0);
        if (first.getTokenType() != TokenType.Id && first.getTokenType() != TokenType.Keyword) {
            throw new IllegalArgumentException("Expected identifier");
        }
        JotlinToken id = first;
        tokens.remove(0);
        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.LineEnd) {
            throw new IllegalArgumentException("Expected line ending after Include statement");
        }
        NewLineNode nl = NewLineNode.parse(tokens);
        return new IncludeNode(id,nl);

    }

    @Override
    public boolean validate() throws Exception {
        boolean valid = (id != null && (id.getTokenType() == TokenType.Id)) || ((id.getTokenType() == TokenType.Keyword) && !id.getToken().isEmpty());
        if(!valid) {return false;}
        if(SymbolTable.pass == 2 && valid) { 
            SymbolTable.addInclude(id.getToken());
            String filePath = SymbolTable.getFilePath(id.getToken());
            String currClass = SymbolTable.getCurrClass();
            String currParent = SymbolTable.getParent();
            if(filePath == null) {return false;}
            JotlinTree tree = JotlinParser.parse(JotlinTokenizer.tokenize(filePath));
            SymbolTable.setCurrClass(currClass);
            SymbolTable.setCurrParent(currParent);
            try {
                return tree.validate();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
        return valid;
    }

    @Override
    public String convertToJava() {
        String fileName = SymbolTable.getFilePath(id != null? id.getToken():null);
        if(fileName != null) {
            Path currentFile = Paths.get(SymbolTable.filePath);
            Path importedFile = Paths.get(fileName);

            boolean sameDirectory = currentFile.getParent().equals(importedFile.getParent());
            if (sameDirectory) {
                return "";
            }
            else {
                String[] parts = fileName.split("/");
                fileName = parts[parts.length - 1];
                fileName = fileName.replace(".jott", ";");
            }
        }
        else {
            fileName = "";
        }
        return "import " +  fileName + nl.convertToJava();
    }

    @Override
    public String convertToJotlin() {
        return "Include " +  (id != null ?  id.getToken():"") + ";" + nl.convertToJotlin();
    }

    public String getName() { return id.getToken(); }
}
