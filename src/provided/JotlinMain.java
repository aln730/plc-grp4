package provided;

import created.*;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JotlinMain {

    public static void main(String[] args) {
        SymbolTable.reset();
        JotlinTree tree = JotlinParser.parse(JotlinTokenizer.tokenize(args[0]));
        JotlinAnalyzer.analyze(tree);
        //create new file name and put into new directory outJava
        String filePath = Path.of(args[0]).getFileName().toString();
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
}
