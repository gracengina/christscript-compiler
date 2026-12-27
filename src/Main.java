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

        System.out.println(" TOKEN STREAM ");
        for (Token t : lexer.tokens) {
        System.out.printf("[%d:%d] %-12s '%s'%n", t.line, t.column, t.type, t.lexeme);        }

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

        System.out.println("\n AST ");
        System.out.println(program);

        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.analyze(program);

        if (!analyzer.errors.isEmpty()) {
            analyzer.errors.forEach(System.err::println);
            System.exit(1);
        }

        System.out.println("\n SYMBOL TABLE (GLOBALS) ");
        System.out.println(analyzer.symtab.globals);

        System.out.println("\n ANNOTATED EXPRESSION TYPES ");
        analyzer.exprTypes.forEach((expr, type) ->
            System.out.println(expr.getClass().getSimpleName() + " : " + type)
        );

        IRGenerator ir = new IRGenerator();
        ir.generate(program);

        System.out.println("\nTHREE-ADDRESS CODE (IR) ");
        for (String line : ir.code) {
            System.out.println(line);
        }
    }
}