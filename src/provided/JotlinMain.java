package provided;

import created.*;
import java.util.HashMap;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JotlinMain {

    public static void main(String[] args) {
        SymbolTable.pass = 1;
        HashMap<String,JotlinTree> trees = new HashMap<>();
        for(String arg:args) {
            SymbolTable.reset();
            SymbolTable.filePath = arg;
            JotlinTree tree = JotlinParser.parse(JotlinTokenizer.tokenize(arg));
            trees.put(arg,tree);
            System.out.println(SymbolTable.filePath);
            JotlinAnalyzer.analyze(tree);
        }
        SymbolTable.pass = 2;
        for(String treeFile:trees.keySet()) {
            JotlinTree tree = trees.get(treeFile);
            JotlinAnalyzer.analyze(tree);
            //create new file name and put into new directory outJava
            String filePath = Path.of(treeFile).getFileName().toString();
            String filename = filePath.replace(".jott", ".java");
            Path directPath = Paths.get("outJava", filename);
            try{
                //if directory doesn't exist create new one
                if(directPath.getParent() != null){
                    Files.createDirectories(directPath.getParent());
                }
                //write converted jott into new java file
                try(FileWriter writer = new FileWriter(directPath.toFile())){
                    writer.write(tree.convertToJava());
                }
            } catch (IOException e){
                System.out.print("Error with creating java file");
            }
        }
        for(String c: SymbolTable.classes.keySet()) {
            System.out.println(SymbolTable.classes.get(c).constructors);
        }
    }
}
