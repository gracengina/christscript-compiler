import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java -cp build Main <source-file.cs>");
            return;
        }

        String source = Files.readString(Paths.get(args[0]));
        Lexer lexer = new Lexer(source);
        lexer.tokenize();

        System.out.println("=== TOKENS ===");
        for (Token t : lexer.tokens) {
            System.out.println(t);
        }

        if (!lexer.errors.isEmpty()) {
            System.out.println("\n=== ERRORS ===");
            for (String err : lexer.errors) {
                System.err.println(err);
            }
            System.exit(1);
        }
    }
}