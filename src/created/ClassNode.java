package created;

import java.util.ArrayList;
import provided.*;

public class ClassNode implements JotlinTree {
    private final ArrayList<IncludeNode> includes;
    private final ClassDefNode classDef;

    private ClassNode(ArrayList<IncludeNode> includes, ClassDefNode classDef) {
        this.includes = includes;
        this.classDef = classDef;
    }

    public static ClassNode parse(ArrayList<JotlinToken> tokens) {
        ArrayList<IncludeNode> includes = new ArrayList<>();
        while (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.LineEnd) {
            tokens.remove(0);
        }
        while (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.Keyword && tokens.get(0).getToken().equals("Include")) {
            includes.add(IncludeNode.parse(tokens));
            while (!tokens.isEmpty() && tokens.get(0).getTokenType() == TokenType.LineEnd) {
                tokens.remove(0);
            }
        }
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Expected a class definition");
        }
        ClassDefNode classDef = ClassDefNode.parse(tokens);
        if (!tokens.isEmpty()) {
            throw new IllegalArgumentException("Unexpected token after class definition: " + tokens.get(0) + " " + tokens);
        }
        return new ClassNode(includes, classDef);
    }

    @Override
    public boolean validate() throws Exception {
        boolean valid = false;
        try {
            String className = classDef.getClassName();
            if(className == null) {return false;}
            SymbolTable.setCurrClass(className);
            String parentName = classDef.getParentClass();
            if(parentName == null) {return false;}
            SymbolTable.setCurrParent(parentName);
            if(SymbolTable.pass == 1) SymbolTable.addPath(className,SymbolTable.filePath);

            for (IncludeNode include : includes) {
                if (include == null || !include.validate()) {
                    return false;
                }
            }
            valid = classDef != null && classDef.validate();
            return valid;
        }
        finally {
            if(valid) {
                SymbolTable.removePrivate();
            }
        }
    }

    @Override
    public String convertToJava() {
        StringBuilder result = new StringBuilder();
        result.append("import java.util.*;\r\n");
        for (IncludeNode include : includes) {
            result.append(include.convertToJava()).append("\n");
        }
        result.append(classDef.convertToJava());
        return result.toString();
    }

    @Override
    public String convertToJotlin() {
        StringBuilder result = new StringBuilder();
        for (IncludeNode include : includes) {
            result.append(include.convertToJotlin()).append("\n");
        }
        result.append(classDef.convertToJotlin());
        return result.toString();
    }
}