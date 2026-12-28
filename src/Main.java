import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java -cp build Main <source-file.cs>");
            return;
        }

        java.nio.file.Path sourcePath = Paths.get(args[0]);
        if (!Files.isRegularFile(sourcePath)) {
            System.err.println("[INPUT ERROR] Source file not found: " + sourcePath);
            System.exit(1);
        }
        String source = Files.readString(sourcePath);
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

        System.out.println("\nAST ");
        program.print("");

        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.analyze(program);

        if (!analyzer.errors.isEmpty()) {
            analyzer.errors.forEach(System.err::println);
            System.exit(1);
        }

        System.out.println("\n SYMBOL TABLE (GLOBALS) ");
        System.out.println(analyzer.symtab.globals);
        System.out.println("\n SYMBOL TABLE (LOCAL BINDINGS) ");
        if (analyzer.symtab.localBindings.isEmpty()) {
            System.out.println("{}");
        } else {
            analyzer.symtab.localBindings.values().stream()
                .sorted(java.util.Comparator
                    .comparingInt((SymbolTable.Symbol s) -> s.scopeId)
                    .thenComparingInt(s -> s.bindingId))
                .forEach(s -> System.out.printf("%s -> %s (scope=%d, binding=%d, ir=%s)%n",
                    s.name, s.type, s.scopeId, s.bindingId, s.irName));
        }

        System.out.println("\nANNOTATED AST");
        program.print("", e -> {
            String type = analyzer.exprTypes.get(e);
            String note = type == null ? "" : " : " + type;
            if (e instanceof ASTNode.VarExpr v && analyzer.varSymbols.containsKey(v)) {
                note += " -> " + analyzer.varSymbols.get(v).irName;
            }
            return note;
        });
        IRGenerator ir = new IRGenerator(analyzer);
        ir.generate(program);

        System.out.println("\nTHREE-ADDRESS CODE (IR) ");
        for (String line : ir.code) {
            System.out.println(line);
        }
    }
}
