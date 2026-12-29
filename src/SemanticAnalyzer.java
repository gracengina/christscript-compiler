import java.util.*;

public class SemanticAnalyzer {
    public final SymbolTable symtab = new SymbolTable();
    public final List<String> errors = new ArrayList<>();
    public final Map<ASTNode.Expr, String> exprTypes = new IdentityHashMap<>();
    public final Map<ASTNode.VarExpr, SymbolTable.Symbol> varSymbols = new IdentityHashMap<>();
    public final Map<ASTNode.AssignStmt, SymbolTable.Symbol> assignSymbols = new IdentityHashMap<>();
    public final Map<ASTNode.VarDecl, SymbolTable.Symbol> declSymbols = new IdentityHashMap<>();

    public void analyze(ASTNode.Program program) {
        // Pass 1: Register all global characters and locations
        for (ASTNode.GlobalDecl g : program.globals()) {
            if (!symtab.defineGlobal(g.name(), g.kind())) {
                error(g.line(), g.col(), "Duplicate global declaration '" + g.name() + "'");
            }
        }

        // Pass 2: Register all scene names globally (unique across characters, locations, scenes)
        for (ASTNode.SceneDecl s : program.scenes()) {
            if (!symtab.defineGlobal(s.name(), "scene")) {
                error(s.line(), s.col(), "Duplicate global name '" + s.name() + "' for scene");
            }
        }

        // Pass 3: Validate each scene's location and body
        for (ASTNode.SceneDecl s : program.scenes()) {
            String locKind = symtab.lookupGlobal(s.location());
            if (!"location".equals(locKind)) {
                error(s.line(), s.col(), "Scene '" + s.name() + "' references undeclared location '" + s.location() + "'"
                        + suggestGlobal(s.location(), "location"));
            }
            checkBlock(s.body());
        }
    }

    private void checkBlock(ASTNode.Block block) {
        symtab.enterScope();
        for (ASTNode.Stmt stmt : block.stmts()) {
            checkStmt(stmt);
        }
        symtab.exitScope();
    }

    private void checkStmt(ASTNode.Stmt stmt) {
        if (stmt instanceof ASTNode.VarDecl v) {
            // Initializer is evaluated BEFORE adding the variable to the current scope
            String initType = checkExpr(v.init());
            if (!initType.equals("error") && !initType.equals(v.type())) {
                error(v.line(), v.col(), "Type mismatch in declaration of '" + v.name() +
                        "': expected " + v.type() + ", got " + initType);
            }
            SymbolTable.Symbol binding = symtab.defineLocalBinding(v.name(), v.type());
            if (binding == null) {
                String msg = symtab.lookupGlobal(v.name()) != null
                        ? "Variable '" + v.name() + "' cannot share a name with a global declaration"
                        : "Variable '" + v.name() + "' is already declared in this scope";
                error(v.line(), v.col(), msg);
            } else {
                declSymbols.put(v, binding);
            }
        } else if (stmt instanceof ASTNode.AssignStmt a) {
            SymbolTable.Symbol symbol = symtab.lookupLocalSymbol(a.name());
            String varType = symbol == null ? null : symbol.type;
            String valType = checkExpr(a.value());
            if (varType == null) {
                error(a.line(), a.col(), "Undeclared variable '" + a.name() + "'"
                        + NameSuggester.hint(a.name(), symtab.visibleVariables()));
            } else if (!valType.equals("error") && !valType.equals(varType)) {
                error(a.line(), a.col(), "Cannot assign " + valType + " to variable '" +
                        a.name() + "' of type " + varType);
            } else {
                assignSymbols.put(a, symbol);
            }
        } else if (stmt instanceof ASTNode.SpeakStmt s) {
            if (!"character".equals(symtab.lookupGlobal(s.character()))) {
                error(s.line(), s.col(), "Undeclared character '" + s.character() + "' in speak statement"
                        + suggestGlobal(s.character(), "character"));
            }
            String msgType = checkExpr(s.message());
            if (!msgType.equals("error") && !msgType.equals("text")) {
                error(s.line(), s.col(), "speak message must be of type text, got " + msgType);
            }
        } else if (stmt instanceof ASTNode.MoveStmt m) {
            if (!"character".equals(symtab.lookupGlobal(m.character()))) {
                error(m.line(), m.col(), "Undeclared character '" + m.character() + "' in move statement"
                        + suggestGlobal(m.character(), "character"));
            }
            if (!"location".equals(symtab.lookupGlobal(m.location()))) {
                error(m.line(), m.col(), "Undeclared location '" + m.location() + "' in move statement"
                        + suggestGlobal(m.location(), "location"));
            }
        } else if (stmt instanceof ASTNode.IfStmt i) {
            String condType = checkExpr(i.cond());
            if (!condType.equals("error") && !condType.equals("bool")) {
                error(i.line(), i.col(), "if condition must be of type bool, got " + condType);
            }
            checkBlock(i.thenBranch());
            if (i.elseBranch() != null) checkBlock(i.elseBranch());
        } else if (stmt instanceof ASTNode.RepeatStmt r) {
            String countType = checkExpr(r.count());
            if (!countType.equals("error") && !countType.equals("int")) {
                error(r.line(), r.col(), "repeat count must be of type int, got " + countType);
            } else {
                ConstResult count = evalConstResult(r.count());
                // Overflow has already been reported at the operator that caused it.
                if (count.kind == ConstKind.VALUE && count.value < 0) {
                    error(r.line(), r.col(), "repeat count cannot be negative (evaluates to " + count.value + ")");
                }
            }
            checkBlock(r.body());}
        }

    private String checkExpr(ASTNode.Expr expr) {
        String type = "error";
        if (expr instanceof ASTNode.LiteralExpr l) {
            type = l.type();
            if (l.type().equals("int")) {
                try {
                    Integer.parseInt(l.value());
                } catch (NumberFormatException ex) {
                    error(l.line(), l.col(), "Integer literal '" + l.value() +
                            "' exceeds 32-bit signed int range");
                }
            }
        } else if (expr instanceof ASTNode.VarExpr v) {
            SymbolTable.Symbol symbol = symtab.lookupLocalSymbol(v.name());
            if (symbol == null) {
                error(v.line(), v.col(), "Undeclared variable '" + v.name() + "'"
                        + NameSuggester.hint(v.name(), symtab.visibleVariables()));
            } else {
                type = symbol.type;
                varSymbols.put(v, symbol);
            }
        } else if (expr instanceof ASTNode.UnaryExpr u) {
            if (u.op().equals("-")
                && u.operand() instanceof ASTNode.LiteralExpr operand
                && operand.type().equals("int")
                && operand.value().equals("2147483648")) {
                exprTypes.put(operand, "int");
                type = "int";
                exprTypes.put(u, type);
                return type;
            }
            String t = checkExpr(u.operand());
            if (u.op().equals("-")) {
                if (t.equals("int")) {
                    type = "int";
                    if (evalConstResult(u).kind == ConstKind.OVERFLOW && !alreadyFaulty(u.operand())) {
                        error(u.line(), u.col(), "Integer overflow in constant expression");
                    }
                }
                else if (!t.equals("error")) error(u.line(), u.col(), "Unary '-' requires int, got " + t);
            } else if (u.op().equals("not")) {
                if (t.equals("bool")) type = "bool";
                else if (!t.equals("error")) error(u.line(), u.col(), "Unary 'not' requires bool, got " + t);
            }
        } else if (expr instanceof ASTNode.BinaryExpr b) {
            String lt = checkExpr(b.left());
            String rt = checkExpr(b.right());
            if (!lt.equals("error") && !rt.equals("error")) {
                switch (b.op()) {
                    case "+", "-", "*", "/" -> {
                        if (lt.equals("int") && rt.equals("int")) {
                            type = "int";
                            ConstResult constResult = evalConstResult(b);
                            if (alreadyFaulty(b.left()) || alreadyFaulty(b.right())) {
                                // Reported where it happened; do not report it again.
                            } else if (constResult.kind == ConstKind.OVERFLOW) {
                                error(b.line(), b.col(), "Integer overflow in constant expression");
                            } else if (constResult.kind == ConstKind.DIVIDE_BY_ZERO) {
                                error(b.line(), b.col(), "Compile-time division by zero");
                            }
                        } else {error(b.line(), b.col(), "Operator '" + b.op() + "' requires int operands, got " + lt + " and " + rt);
                        }
                    }
                    case "<", "<=", ">", ">=" -> {
                        if (lt.equals("int") && rt.equals("int")) type = "bool";
                        else error(b.line(), b.col(), "Operator '" + b.op() + "' requires int operands, got " + lt + " and " + rt);
                    }
                    case "==", "!=" -> {
                        if (lt.equals(rt)) type = "bool";
                        else error(b.line(), b.col(), "Operator '" + b.op() + "' requires matching types, got " + lt + " and " + rt);
                    }
                    case "and", "or" -> {
                        if (lt.equals("bool") && rt.equals("bool")) type = "bool";
                        else error(b.line(), b.col(), "Operator '" + b.op() + "' requires bool operands, got " + lt + " and " + rt);
                    }
                }
            }
        }
        exprTypes.put(expr, type);
        return type;
    }

    /** True if a constant fault lies inside this operand, so it is already reported. */
    private boolean alreadyFaulty(ASTNode.Expr e) {
        ConstKind kind = evalConstResult(e).kind;
        return kind == ConstKind.OVERFLOW || kind == ConstKind.DIVIDE_BY_ZERO;
    }

    /** Suggests only names of the kind that is valid at this point. */
    private String suggestGlobal(String name, String kind) {
        return NameSuggester.hint(name, symtab.globalsOfKind(kind));
    }

    private void error(int line, int col, String msg) {
        errors.add(String.format("[SEMANTIC ERROR] Line %d, Col %d: %s", line, col, msg));
    }

    private enum ConstKind { UNKNOWN, VALUE, OVERFLOW, DIVIDE_BY_ZERO }

    private record ConstResult(ConstKind kind, int value) {}

    private ConstResult evalConstResult(ASTNode.Expr e) {
        if (e instanceof ASTNode.LiteralExpr l && l.type().equals("int")) {
            try {
                return new ConstResult(ConstKind.VALUE, Integer.parseInt(l.value()));
            } catch (NumberFormatException ex) {
                return new ConstResult(ConstKind.OVERFLOW, 0);
            }
        }
        if (e instanceof ASTNode.UnaryExpr u && u.op().equals("-")) {
            if (u.operand() instanceof ASTNode.LiteralExpr l
                && l.type().equals("int")
                && l.value().equals("2147483648")) {
                return new ConstResult(ConstKind.VALUE, Integer.MIN_VALUE);
            }
            ConstResult operand = evalConstResult(u.operand());
            if (operand.kind != ConstKind.VALUE) return operand;
            if (operand.value == Integer.MIN_VALUE) {
                return new ConstResult(ConstKind.OVERFLOW, 0);
            }
            return new ConstResult(ConstKind.VALUE, -operand.value);
        }
        if (e instanceof ASTNode.BinaryExpr b) {
            ConstResult left = evalConstResult(b.left());
            ConstResult right = evalConstResult(b.right());
            if (left.kind != ConstKind.VALUE) return left;
            if (right.kind != ConstKind.VALUE) return right;
            try {
                long result = switch (b.op()) {
                    case "+" -> (long) left.value + right.value;
                    case "-" -> (long) left.value - right.value;
                    case "*" -> (long) left.value * right.value;
                    case "/" -> {
                        if (right.value == 0) {
                            yield Long.MIN_VALUE;
                        }
                        if (left.value == Integer.MIN_VALUE && right.value == -1) {
                            yield Long.MAX_VALUE;
                        }
                        yield (long) (left.value / right.value);
                    }
                    default -> Long.MIN_VALUE;
                };
                if (b.op().equals("/") && right.value == 0) {
                    return new ConstResult(ConstKind.DIVIDE_BY_ZERO, 0);
                }
                if (b.op().equals("/") && left.value == Integer.MIN_VALUE && right.value == -1) {
                    return new ConstResult(ConstKind.OVERFLOW, 0);
                }
                if (result < Integer.MIN_VALUE || result > Integer.MAX_VALUE) {
                    return new ConstResult(ConstKind.OVERFLOW, 0);
                }
                return new ConstResult(ConstKind.VALUE, (int) result);
            } catch (ArithmeticException ex) {
                return new ConstResult(ConstKind.OVERFLOW, 0);
            }
        }
        return new ConstResult(ConstKind.UNKNOWN, 0);
    }
}