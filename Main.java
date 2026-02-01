import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {

        String sourceCode = Files.readString(Path.of("PotionBrewer.java"));

        SymbolTable symbolTable = new SymbolTable();
        Lexer lexer = new Lexer(sourceCode, symbolTable);

        List<Token> tokens = lexer.tokenize();

        System.out.println("=== TOKENS ===");
        for (Token t : tokens) {
            System.out.println(t);
        }

        symbolTable.print();
    }
}
