package created;

import java.util.ArrayList;
import provided.*;

public class ClassDefNode implements JotlinTree {
    private final JotlinToken moduleName;
    private final JotlinToken subclassName;
    private final boolean oneLine;
    private final NewLineNode newLines;
    private final ClassBodyNode classBody;

    private ClassDefNode(JotlinToken moduleName, JotlinToken subclassName, boolean oneLine, NewLineNode newLines, ClassBodyNode classBody) {
        this.moduleName = moduleName;
        this.subclassName = subclassName;
        this.oneLine = oneLine;
        this.classBody = classBody;
        this.newLines = newLines;
    }

    public static ClassDefNode parse(ArrayList<JotlinToken> tokens) {
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expected Module");
        }
        JotlinToken first = tokens.get(0);
        if (first.getTokenType() != TokenType.Keyword || !first.getToken().equals("Module")) {
            throw new IllegalArgumentException("Expected 'Module'");
        }
        tokens.remove(0);
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expected module name");
        }
        first = tokens.get(0);
        if (first.getTokenType() != TokenType.Keyword) {
            throw new IllegalArgumentException("Expected module name");
        }
        JotlinToken moduleName = first;
        tokens.remove(0);

        boolean oneLine = true;
        if (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.LineEnd) {
            oneLine = false;
            while (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.LineEnd) {
                tokens.remove(0);
            }
        }

        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expected Subclass");
        }
        first = tokens.get(0);
        if (first.getTokenType() != TokenType.Keyword || !first.getToken().equals("Subclass")) {
            throw new IllegalArgumentException("Expected 'Subclass'");
        }
        tokens.remove(0);
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expected subclass name");
        }
        first = tokens.get(0);
        if (first.getTokenType() != TokenType.Keyword) {
            throw new IllegalArgumentException("Expected subclass name");
        }
        JotlinToken subclassName = first;
        tokens.remove(0);
        if (tokens.isEmpty() || tokens.get(0).getTokenType() != TokenType.LineEnd) {
            throw new IllegalArgumentException("Expected line ending after subclass name");
        }
        NewLineNode nl = NewLineNode.parse(tokens);
        ClassBodyNode classBody = ClassBodyNode.parse(tokens);
        return new ClassDefNode(moduleName, subclassName, oneLine, nl, classBody);
    }

    public String getClassName() {return moduleName != null? moduleName.getToken():null;}

    public String getParentClass() {return subclassName != null? subclassName.getToken():null;}
    @Override
    public boolean validate() throws Exception {
        String c = moduleName != null ? moduleName.getToken():null;
        if(c == null) {return false;}
        boolean valid = classBody != null && classBody.validate() && !moduleName.getToken().isEmpty() 
        && subclassName != null && !subclassName.getToken().isEmpty();
        if(valid) {
            if(!SymbolTable.getParent().equals("Object") && SymbolTable.pass == 2) {
                String parent = SymbolTable.getParent();
                String curr = SymbolTable.getCurrClass();
                String path = SymbolTable.getFilePath(subclassName.getToken());
                if(path == null) { return false;}
                JotlinTree tree = JotlinParser.parse(JotlinTokenizer.tokenize(path));
                try {
                    return tree.validate();
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
                SymbolTable.setCurrClass(curr);
                SymbolTable.setCurrParent(parent);
            }
        }
        return valid;
    }

    @Override
    public String convertToJava() {
        StringBuilder result = new StringBuilder();
        result.append("class ").append(moduleName.getToken()).append(" extends ").append(subclassName.getToken()).append(" {\n");
        result.append(classBody.convertToJava());
        result.append("}\n");
        return result.toString();   
    }

    @Override
    public String convertToJotlin() {
        String separator = oneLine ? " " : "\n";
        return "Module " + moduleName.getToken() + separator + "Subclass " + subclassName.getToken() + newLines.convertToJotlin() + classBody.convertToJotlin();
    }
}

