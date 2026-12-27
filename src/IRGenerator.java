import java.util.*;

public class IRGenerator {
    public final List<String> code = new ArrayList<>();
    private int tempCount = 0;
    private int labelCount = 0;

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
            emit("DECL " + v.name() + " : " + v.type());
            emit(v.name() + " = " + val);
        } else if (stmt instanceof ASTNode.AssignStmt a) {
            String val = genExpr(a.value());
            emit(a.name() + " = " + val);
        } else if (stmt instanceof ASTNode.SpeakStmt s) {
            String msg = genExpr(s.message());
            emit("SPEAK " + s.character() + ", " + msg);
        } else if (stmt instanceof ASTNode.MoveStmt m) {
            emit("MOVE " + m.character() + ", " + m.location());
        } else if (stmt instanceof ASTNode.IfStmt i) {
            String cond = genExpr(i.cond());
            String elseLabel = newLabel();
            String endLabel = newLabel();
            emit("IF_FALSE " + cond + " GOTO " + (i.elseBranch() != null ? elseLabel : endLabel));
            genBlock(i.thenBranch());
            if (i.elseBranch() != null) {
                emit("GOTO " + endLabel);
                emit(elseLabel + ":");
                genBlock(i.elseBranch());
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
            return l.type().equals("text") ? "\"" + l.value() + "\"" : l.value();
        } else if (expr instanceof ASTNode.VarExpr v) {
            return v.name();
        } else if (expr instanceof ASTNode.UnaryExpr u) {
            String operand = genExpr(u.operand());
            String t = newTemp();
            emit(t + " = " + u.op() + " " + operand);
            return t;
        } else if (expr instanceof ASTNode.BinaryExpr b) {
            String left = genExpr(b.left());
            String right = genExpr(b.right());

            // Original Improvement: Constant folding for integer literals
            if (isIntLiteral(left) && isIntLiteral(right)) {
                int l = Integer.parseInt(left);
                int r = Integer.parseInt(right);
                Integer folded = switch (b.op()) {
                    case "+" -> l + r;
                    case "-" -> l - r;
                    case "*" -> l * r;
                    case "/" -> (r != 0) ? l / r : null;
                    default -> null;
                };
                if (folded != null) return String.valueOf(folded);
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
}