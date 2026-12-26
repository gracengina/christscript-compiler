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
        if (!lexer.errors.isEmpty()) {
            lexer.errors.forEach(System.err::println);
            System.exit(1);
        }

        Parser parser = new Parser(lexer.tokens);
        ASTNode.Program program = parser.parse();
        if (!parser.errors.isEmpty()) {
            parser.errors.forEach(System.err::println);
            System.exit(1);
        }

        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.analyze(program);
        if (!analyzer.errors.isEmpty()) {
            analyzer.errors.forEach(System.err::println);
            System.exit(1);
        }

        System.out.println("=== GLOBAL SYMBOL TABLE ===");
        analyzer.symtab.globals.forEach((k, v) -> System.out.println("  " + v + " -> " + k));

        System.out.println("\n=== VALIDATED AST ===");
        program.print("");
    }
}