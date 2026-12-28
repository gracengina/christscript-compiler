import java.util.*;

public class IRGenerator {
    public final List<String> code = new ArrayList<>();
    private final Map<ASTNode.VarExpr, SymbolTable.Symbol> varSymbols;
    private final Map<ASTNode.AssignStmt, SymbolTable.Symbol> assignSymbols;
    private final Map<ASTNode.VarDecl, SymbolTable.Symbol> declSymbols;
    private int tempCount = 0;
    private int labelCount = 0;

    public IRGenerator() {
        this.varSymbols = null;
        this.assignSymbols = null;
        this.declSymbols = null;
    }

    public IRGenerator(SemanticAnalyzer analyzer) {
        this.varSymbols = analyzer.varSymbols;
        this.assignSymbols = analyzer.assignSymbols;
        this.declSymbols = analyzer.declSymbols;
    }

    private String newTemp() { return "t" + (tempCount++); }
    private String newLabel() { return "L" + (labelCount++); }
    private void emit(String instr) { code.add(instr); }

    public List<String> generate(ASTNode.Program program) {
        for (ASTNode.GlobalDecl g : program.globals()) {
            emit("DECLARE_" + g.kind().toUpperCase() + " " + g.name());
        }
        for (ASTNode.SceneDecl s : program.scenes()) {
            emit("SCENE_START " + s.name() + " AT " + s.location());
            genBlock(s.body());
            emit("SCENE_END " + s.name());
        }
        return code;
    }

    private void genBlock(ASTNode.Block block) {
        emit("SCOPE_ENTER");
        for (ASTNode.Stmt stmt : block.stmts()) {
            genStmt(stmt);
        }
        emit("SCOPE_EXIT");
    }

    private void genStmt(ASTNode.Stmt stmt) {
        if (stmt instanceof ASTNode.VarDecl v) {
            String val = genExpr(v.init());
            String binding = bindingName(v);
            emit("DECL " + binding + " : " + v.type());
            emit(binding + " = " + val);
        } else if (stmt instanceof ASTNode.AssignStmt a) {
            String val = genExpr(a.value());
            emit(bindingName(a) + " = " + val);
        } else if (stmt instanceof ASTNode.SpeakStmt s) {
            String msg = genExpr(s.message());
            emit("SPEAK " + s.character() + ", " + msg);
        } else if (stmt instanceof ASTNode.MoveStmt m) {
            emit("MOVE " + m.character() + ", " + m.location());
        } else if (stmt instanceof ASTNode.IfStmt i) {
            String cond = genExpr(i.cond());
            String endLabel = newLabel();
            if (i.elseBranch() != null) {
                String elseLabel = newLabel();
                emit("IF_FALSE " + cond + " GOTO " + elseLabel);
                genBlock(i.thenBranch());
                emit("GOTO " + endLabel);
                emit(elseLabel + ":");
                genBlock(i.elseBranch());
            } else {
                emit("IF_FALSE " + cond + " GOTO " + endLabel);
                genBlock(i.thenBranch());
            }
            emit(endLabel + ":");
        } else if (stmt instanceof ASTNode.RepeatStmt r) {
            String countVal = genExpr(r.count());
            String counter = newTemp();
            String startLabel = newLabel();
            String endLabel = newLabel();

            emit("CHECK_NONNEG " + countVal); // runtime check marker
            emit(counter + " = " + countVal);
            emit(startLabel + ":");
            emit("IF_FALSE " + counter + " > 0 GOTO " + endLabel);
            genBlock(r.body());
            emit(counter + " = " + counter + " - 1");
            emit("GOTO " + startLabel);
            emit(endLabel + ":");
        }
    }

    private String genExpr(ASTNode.Expr expr) {
        if (expr instanceof ASTNode.LiteralExpr l) {
            if (l.type().equals("text")) {
                String escaped = l.value()
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"");
                return "\"" + escaped + "\"";
            }
            return l.value();
        } else if (expr instanceof ASTNode.VarExpr v) {
            return bindingName(v);
        } else if (expr instanceof ASTNode.UnaryExpr u) {
            String operand = genExpr(u.operand());
            if (u.op().equals("-") && isIntLiteral(operand)) {
                try {
                    long value = -Long.parseLong(operand);
                    if (value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE) {
                        return String.valueOf(value);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            String t = newTemp();
            emit(t + " = " + u.op() + " " + operand);
            return t;
        } else if (expr instanceof ASTNode.BinaryExpr b) {
            String left = genExpr(b.left());
            String right = genExpr(b.right());

            // Original Improvement: Constant folding for integer literals
            if (isIntLiteral(left) && isIntLiteral(right)) {
                try {
                    long l = Long.parseLong(left);
                    long r = Long.parseLong(right);
                    Long folded = switch (b.op()) {
                        case "+" -> l + r;
                        case "-" -> l - r;
                        case "*" -> l * r;
                        case "/" -> (r != 0
                            && !(l == Integer.MIN_VALUE && r == -1))
                            ? l / r : null;
                        default -> null;
                    };
                    if (folded != null
                        && folded >= Integer.MIN_VALUE
                        && folded <= Integer.MAX_VALUE) {
                        return String.valueOf(folded);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            if (b.op().equals("/")) {
                emit("CHECK_NONZERO " + right);
            }
            String t = newTemp();
            emit(t + " = " + left + " " + b.op() + " " + right);
            return t;
        }
        return "";
    }

    private boolean isIntLiteral(String s) {
        return s.matches("-?\\d+");
    }

    private String bindingName(ASTNode.VarDecl decl) {
        if (declSymbols != null) {
            SymbolTable.Symbol symbol = declSymbols.get(decl);
            if (symbol != null) return symbol.irName;
        }
        return decl.name();
    }

    private String bindingName(ASTNode.AssignStmt assign) {
        if (assignSymbols != null) {
            SymbolTable.Symbol symbol = assignSymbols.get(assign);
            if (symbol != null) return symbol.irName;
        }
        return assign.name();
    }

    private String bindingName(ASTNode.VarExpr expr) {
        if (varSymbols != null) {
            SymbolTable.Symbol symbol = varSymbols.get(expr);
            if (symbol != null) return symbol.irName;
        }
        return expr.name();
    }
}