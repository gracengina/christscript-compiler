import java.util.List;
import java.util.function.Function;

public interface ASTNode {
    /** note supplies the annotation for each expression ("" before semantic analysis). */
    void print(String indent, Function<Expr, String> note);

    default void print(String indent) { print(indent, e -> ""); }

    record GlobalDecl(String kind, String name, int line, int col) implements ASTNode {
        public void print(String i, Function<Expr, String> note) { System.out.println(i + "GlobalDecl(" + kind + " " + name + ")"); }
    }

    record SceneDecl(String name, String location, Block body, int line, int col) implements ASTNode {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Scene(" + name + " at " + location + ")");
            body.print(i + "  ", note);
        }
    }

    record Program(List<GlobalDecl> globals, List<SceneDecl> scenes) implements ASTNode {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Program");
            globals.forEach(g -> g.print(i + "  ", note));
            scenes.forEach(s -> s.print(i + "  ", note));
        }
    }

    // Statements
    interface Stmt extends ASTNode {}

    record Block(List<Stmt> stmts, int line, int col) implements Stmt {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Block");
            stmts.forEach(s -> s.print(i + "  ", note));
        }
    }

    record VarDecl(String name, String type, Expr init, int line, int col) implements Stmt {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "VarDecl(Christ " + name + ": " + type + ")");
            init.print(i + "  ", note);
        }
    }

    record AssignStmt(String name, Expr value, int line, int col) implements Stmt {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Assign(" + name + ")");
            value.print(i + "  ", note);
        }
    }

    record SpeakStmt(String character, Expr message, int line, int col) implements Stmt {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Speak(" + character + ")");
            message.print(i + "  ", note);
        }
    }

    record MoveStmt(String character, String location, int line, int col) implements Stmt {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Move(" + character + " -> " + location + ")");
        }
    }

    record IfStmt(Expr cond, Block thenBranch, Block elseBranch, int line, int col) implements Stmt {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "If");
            System.out.println(i + "  cond:");
            cond.print(i + "    ", note);
            System.out.println(i + "  then:");
            thenBranch.print(i + "    ", note);
            if (elseBranch != null) {
                System.out.println(i + "  else:");
                elseBranch.print(i + "    ", note);
            }
        }
    }

    record RepeatStmt(Expr count, Block body, int line, int col) implements Stmt {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Repeat");
            System.out.println(i + "  count:");
            count.print(i + "    ", note);
            System.out.println(i + "  body:");
            body.print(i + "    ", note);
        }
    }

    // Expressions
    interface Expr extends ASTNode {
        int line();
        int col();
    }

    record BinaryExpr(Expr left, String op, Expr right, int line, int col) implements Expr {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Binary(" + op + ")" + note.apply(this));
            left.print(i + "  ", note);
            right.print(i + "  ", note);
        }
    }

    record UnaryExpr(String op, Expr operand, int line, int col) implements Expr {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Unary(" + op + ")" + note.apply(this));
            operand.print(i + "  ", note);
        }
    }

    record LiteralExpr(String type, String value, int line, int col) implements Expr {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Literal(" + type + ": " + value + ")" + note.apply(this));
        }
    }

    record VarExpr(String name, int line, int col) implements Expr {
        public void print(String i, Function<Expr, String> note) {
            System.out.println(i + "Var(" + name + ")" + note.apply(this));
        }
    }
}