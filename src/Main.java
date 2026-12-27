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

        System.out.println("\nANNOTATED EXPRESSION TYPES");
        analyzer.exprTypes.entrySet().stream()
            .sorted(java.util.Comparator
                .comparingInt((java.util.Map.Entry<ASTNode.Expr, String> e) -> e.getKey().line())
                .thenComparingInt(e -> e.getKey().col()))
            .forEach(e -> {
                ASTNode.Expr expr = e.getKey();
                System.out.printf("Line %2d, Col %2d | %-11s %-20s : %s%n",
                    expr.line(),
                    expr.col(),
                    expr.getClass().getSimpleName(),
                    "(" + describeExpr(expr) + ")",
                    e.getValue());
    });
        IRGenerator ir = new IRGenerator();
        ir.generate(program);

        System.out.println("\nTHREE-ADDRESS CODE (IR) ");
        for (String line : ir.code) {
            System.out.println(line);
        }
    }
    private static String describeExpr(ASTNode.Expr e) {
        if (e instanceof ASTNode.LiteralExpr l) {
            return l.type().equals("text") ? "\"" + l.value() + "\"" : l.value();
        }
        if (e instanceof ASTNode.VarExpr v) {
            return v.name();
        }
        if (e instanceof ASTNode.UnaryExpr u) {
            String inner = describeExpr(u.operand());
            if (u.operand() instanceof ASTNode.BinaryExpr) inner = "(" + inner + ")";
            return u.op() + " " + inner;
        }
        if (e instanceof ASTNode.BinaryExpr b) {
            String left = describeExpr(b.left());
            String right = describeExpr(b.right());
            if (b.left() instanceof ASTNode.BinaryExpr) left = "(" + left + ")";
            if (b.right() instanceof ASTNode.BinaryExpr) right = "(" + right + ")";
            return left + " " + b.op() + " " + right;
        }
        return "";
    }
}