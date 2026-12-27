import java.util.*;

public class SemanticAnalyzer {
    public final SymbolTable symtab = new SymbolTable();
    public final List<String> errors = new ArrayList<>();
    public final Map<ASTNode.Expr, String> exprTypes = new IdentityHashMap<>();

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
                error(s.line(), s.col(), "Scene '" + s.name() + "' references undeclared location '" + s.location() + "'");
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
            if (!symtab.defineLocal(v.name(), v.type())) {
                String msg = symtab.lookupGlobal(v.name()) != null
                        ? "Variable '" + v.name() + "' cannot share a name with a global declaration"
                        : "Variable '" + v.name() + "' is already declared in this scope";
                error(v.line(), v.col(), msg);
            }
        } else if (stmt instanceof ASTNode.AssignStmt a) {
            String varType = symtab.lookupLocal(a.name());
            String valType = checkExpr(a.value());
            if (varType == null) {
                error(a.line(), a.col(), "Undeclared variable '" + a.name() + "'");
            } else if (!valType.equals("error") && !valType.equals(varType)) {
                error(a.line(), a.col(), "Cannot assign " + valType + " to variable '" +
                        a.name() + "' of type " + varType);
            }
        } else if (stmt instanceof ASTNode.SpeakStmt s) {
            if (!"character".equals(symtab.lookupGlobal(s.character()))) {
                error(s.line(), s.col(), "Undeclared character '" + s.character() + "' in speak statement");
            }
            String msgType = checkExpr(s.message());
            if (!msgType.equals("error") && !msgType.equals("text")) {
                error(s.line(), s.col(), "speak message must be of type text, got " + msgType);
            }
        } else if (stmt instanceof ASTNode.MoveStmt m) {
            if (!"character".equals(symtab.lookupGlobal(m.character()))) {
                error(m.line(), m.col(), "Undeclared character '" + m.character() + "' in move statement");
            }
            if (!"location".equals(symtab.lookupGlobal(m.location()))) {
                error(m.line(), m.col(), "Undeclared location '" + m.location() + "' in move statement");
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
                Integer constCount = evalConstInt(r.count());
                if (constCount != null && constCount < 0) {
                    error(r.line(), r.col(), "repeat count cannot be negative (evaluates to " + constCount + ")");
                }
            }
            checkBlock(r.body());}
        }

    private String checkExpr(ASTNode.Expr expr) {
        String type = "error";
        if (expr instanceof ASTNode.LiteralExpr l) {
            type = l.type();
        } else if (expr instanceof ASTNode.VarExpr v) {
            String found = symtab.lookupLocal(v.name());
            if (found == null) {
                error(v.line(), v.col(), "Undeclared variable '" + v.name() + "'");
            } else {
                type = found;
            }
        } else if (expr instanceof ASTNode.UnaryExpr u) {
            String t = checkExpr(u.operand());
            if (u.op().equals("-")) {
                if (t.equals("int")) type = "int";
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
                            if (b.op().equals("/")) {
                                Integer divisor = evalConstInt(b.right());
                                if (divisor != null && divisor == 0) {
                                    error(b.line(), b.col(), "Compile-time division by zero");
                                }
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

    private void error(int line, int col, String msg) {
        errors.add(String.format("[SEMANTIC ERROR] Line %d, Col %d: %s", line, col, msg));
    }

    private Integer evalConstInt(ASTNode.Expr e) {
        if (e instanceof ASTNode.LiteralExpr l && l.type().equals("int")) {
            try {
                return Integer.parseInt(l.value());
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        if (e instanceof ASTNode.UnaryExpr u && u.op().equals("-")) {
            Integer val = evalConstInt(u.operand());
            return val == null ? null : -val;
        }
        if (e instanceof ASTNode.BinaryExpr b) {
            Integer left = evalConstInt(b.left());
            Integer right = evalConstInt(b.right());
            if (left == null || right == null) return null;
            return switch (b.op()) {
                case "+" -> left + right;
                case "-" -> left - right;
                case "*" -> left * right;
                case "/" -> right == 0 ? null : left / right;
                default -> null;
            };
        }
        return null;
    }
}