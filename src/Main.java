import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

public class Main {
    private static final Set<String> KNOWN_FLAGS =
        Set.of("--tokens", "--ast", "--symbols", "--annotated", "--ir");

    public static void main(String[] args) throws Exception {
        Set<String> flags = new HashSet<>();
        String fileName = null;

        for (String arg : args) {
            if (KNOWN_FLAGS.contains(arg)) {
                flags.add(arg);
            } else if (!arg.startsWith("--") && fileName == null) {
                fileName = arg;
            } else {
                usage("Unexpected argument: " + arg);
            }
        }
        if (fileName == null) {
            usage("Missing source file");
        }

        java.nio.file.Path sourcePath = Paths.get(fileName);
        if (!Files.isRegularFile(sourcePath)) {
            System.err.println("[INPUT ERROR] Source file not found: " + sourcePath);
            System.exit(1);
        }
        String source = Files.readString(sourcePath);
        Lexer lexer = new Lexer(source);
        lexer.tokenize();

        if (flags.contains("--tokens")) {
            System.out.println(" TOKEN STREAM ");
            for (Token t : lexer.tokens) {
                System.out.printf("[%d:%d] %-12s '%s'%n", t.line, t.column, t.type, t.lexeme);
            }
        }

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

        if (flags.contains("--ast")) {
            System.out.println("\nAST ");
            program.print("");
        }

        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.analyze(program);

        if (!analyzer.errors.isEmpty()) {
            analyzer.errors.forEach(System.err::println);
            if (flags.contains("--symbols") || flags.contains("--annotated") || flags.contains("--ir")) {
                System.err.println("Symbol table, annotated AST and IR skipped because of semantic errors.");
            }
            System.exit(1);
        }

        if (flags.contains("--symbols")) {
            printSymbols(analyzer);
        }

        if (flags.contains("--annotated")) {
            System.out.println("\nANNOTATED AST");
            program.print("", e -> {
                String type = analyzer.exprTypes.get(e);
                String note = type == null ? "" : " : " + type;
                if (e instanceof ASTNode.VarExpr v && analyzer.varSymbols.containsKey(v)) {
                    note += " -> " + analyzer.varSymbols.get(v).irName;
                }
                return note;
            });
        }

        // Always generate, so that tests still catch crashes when --ir is off.
        IRGenerator ir = new IRGenerator(analyzer);
        ir.generate(program);

        if (flags.contains("--ir")) {
            System.out.println("\nTHREE-ADDRESS CODE (IR) ");
            ir.code.forEach(System.out::println);
        }

        if (flags.isEmpty()) {
            System.out.println("Compilation successful.");
        }
    }

    private static void printSymbols(SemanticAnalyzer analyzer) {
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
    }

    private static void usage(String problem) {
        System.err.println("[INPUT ERROR] " + problem);
        System.err.println("Usage: java -cp build Main [--tokens] [--ast] [--symbols] "
            + "[--annotated] [--ir] <source-file.cs>");
        System.exit(1);
    }
}
