import java.util.*;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;
    private int blockDepth = 0; // number of blocks currently open
    public final List<String> errors = new ArrayList<>();

    private static class ParseError extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public ASTNode.Program parse() {
        List<ASTNode.GlobalDecl> globals = new ArrayList<>();
        List<ASTNode.SceneDecl> scenes = new ArrayList<>();

        while (check(TokenType.CHARACTER) || check(TokenType.LOCATION)) {
            int declStart = current;
            Token kw = advance();
            try {
                Token name = consume(TokenType.IDENTIFIER, "Expected identifier after '" + kw.lexeme + "'");
                consume(TokenType.SEMICOLON, "Expected ';' after global declaration");
                globals.add(new ASTNode.GlobalDecl(kw.lexeme, name.lexeme, kw.line, kw.column));
            } catch (ParseError e) { synchronizeTopLevel(declStart); }
        }

        while (!isAtEnd()) {
            int declStart = current;
            try {
                scenes.add(parseScene());
            } catch (ParseError e) { synchronizeTopLevel(declStart); }
        }

        if (scenes.isEmpty() && errors.isEmpty()) {
            Token t = peek();
            error(t, "Program must contain at least one 'scene' declaration");
        }

        return new ASTNode.Program(globals, scenes);
    }

    private ASTNode.SceneDecl parseScene() {
        Token kw = consume(TokenType.SCENE, "Expected 'scene' declaration");
        Token name = consume(TokenType.IDENTIFIER, "Expected scene name");
        consume(TokenType.AT, "Expected 'at' after scene name");
        Token loc = consume(TokenType.IDENTIFIER, "Expected location name after 'at'");
        ASTNode.Block body = parseBlock();
        return new ASTNode.SceneDecl(name.lexeme, loc.lexeme, body, kw.line, kw.column);
    }

    private ASTNode.Block parseBlock() {
        Token open;
        if (check(TokenType.LBRACE)) {
            open = advance();
        } else if (blockDepth > 0 && unmatchedClosers(true) > blockDepth) {
            // There is a spare '}' ahead, so only the '{' was forgotten.
            open = peek();
            error(open, "Expected '{'");
        } else {
            throw error(peek(), "Expected '{'");
        }

        blockDepth++;
        try {
            List<ASTNode.Stmt> stmts = new ArrayList<>();
            while (!check(TokenType.RBRACE) && !isAtEnd() && !atUnclosedScene()) {
                try {
                    stmts.add(parseStatement());
                } catch (ParseError e) { synchronize(); }
            }
            consume(TokenType.RBRACE, "Expected '}' to close block");
            return new ASTNode.Block(stmts, open.line, open.column);
        } finally {
            blockDepth--;
        }
    }

    private ASTNode.Stmt parseStatement() {
        if (match(TokenType.CHRIST)) return parseVarDecl(previous());
        if (match(TokenType.SPEAK))  return parseSpeak(previous());
        if (match(TokenType.MOVE))   return parseMove(previous());
        if (match(TokenType.IF))     return parseIf(previous());
        if (match(TokenType.REPEAT)) return parseRepeat(previous());
        if (check(TokenType.IDENTIFIER)) return parseAssign();
        throw error(peek(), "Unexpected token '" + peek().lexeme + "' in statement");
    }

    private ASTNode.Stmt parseVarDecl(Token kw) {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name after 'Christ'");
        consume(TokenType.COLON, "Expected ':' after variable name");
        Token typeTok = peek();
        if (typeTok.type != TokenType.INT && typeTok.type != TokenType.TEXT && typeTok.type != TokenType.BOOL) {
            throw error(typeTok, "Expected type 'int', 'text', or 'bool'");
        }
        advance();
        consume(TokenType.ASSIGN, "Expected '=' for mandatory initialization");
        ASTNode.Expr init = parseOr();
        consume(TokenType.SEMICOLON, "Expected ';' after variable declaration");
        return new ASTNode.VarDecl(name.lexeme, typeTok.lexeme, init, kw.line, kw.column);
    }

    private ASTNode.Stmt parseAssign() {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name");
        consume(TokenType.ASSIGN, "Expected '=' in assignment");
        ASTNode.Expr value = parseOr();
        consume(TokenType.SEMICOLON, "Expected ';' after assignment");
        return new ASTNode.AssignStmt(name.lexeme, value, name.line, name.column);
    }

    private ASTNode.Stmt parseSpeak(Token kw) {
        Token ch = consume(TokenType.IDENTIFIER, "Expected character name after 'speak'");
        consume(TokenType.COMMA, "Expected ',' after character name");
        ASTNode.Expr msg = parseOr();
        consume(TokenType.SEMICOLON, "Expected ';' after speak statement");
        return new ASTNode.SpeakStmt(ch.lexeme, msg, kw.line, kw.column);
    }

    private ASTNode.Stmt parseMove(Token kw) {
        Token ch = consume(TokenType.IDENTIFIER, "Expected character name after 'move'");
        consume(TokenType.TO, "Expected 'to' after character name");
        Token loc = consume(TokenType.IDENTIFIER, "Expected location name after 'to'");
        consume(TokenType.SEMICOLON, "Expected ';' after move statement");
        return new ASTNode.MoveStmt(ch.lexeme, loc.lexeme, kw.line, kw.column);
    }

    private ASTNode.Stmt parseIf(Token kw) {
        ASTNode.Expr cond = parseOr();
        ASTNode.Block thenBranch = parseBlock();
        ASTNode.Block elseBranch = match(TokenType.ELSE) ? parseBlock() : null;
        return new ASTNode.IfStmt(cond, thenBranch, elseBranch, kw.line, kw.column);
    }

    private ASTNode.Stmt parseRepeat(Token kw) {
        ASTNode.Expr count = parseOr();
        ASTNode.Block body = parseBlock();
        return new ASTNode.RepeatStmt(count, body, kw.line, kw.column);
    }

    // Expressions (lowest -> highest precedence)
    private ASTNode.Expr parseOr() {
        ASTNode.Expr expr = parseAnd();
        while (match(TokenType.OR)) {
            Token op = previous();
            expr = new ASTNode.BinaryExpr(expr, op.lexeme, parseAnd(), op.line, op.column);
        }
        return expr;
    }

    private ASTNode.Expr parseAnd() {
        ASTNode.Expr expr = parseEquality();
        while (match(TokenType.AND)) {
            Token op = previous();
            expr = new ASTNode.BinaryExpr(expr, op.lexeme, parseEquality(), op.line, op.column);
        }
        return expr;
    }

    private ASTNode.Expr parseEquality() {
        ASTNode.Expr expr = parseRelational();
        while (match(TokenType.EQ, TokenType.NEQ)) {
            Token op = previous();
            expr = new ASTNode.BinaryExpr(expr, op.lexeme, parseRelational(), op.line, op.column);
        }
        return expr;
    }

    private ASTNode.Expr parseRelational() {
        ASTNode.Expr expr = parseAdditive();
        while (match(TokenType.LT, TokenType.LTE, TokenType.GT, TokenType.GTE)) {
            Token op = previous();
            expr = new ASTNode.BinaryExpr(expr, op.lexeme, parseAdditive(), op.line, op.column);
        }
        return expr;
    }

    private ASTNode.Expr parseAdditive() {
        ASTNode.Expr expr = parseMultiplicative();
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            Token op = previous();
            expr = new ASTNode.BinaryExpr(expr, op.lexeme, parseMultiplicative(), op.line, op.column);
        }
        return expr;
    }

    private ASTNode.Expr parseMultiplicative() {
        ASTNode.Expr expr = parseUnary();
        while (match(TokenType.STAR, TokenType.SLASH)) {
            Token op = previous();
            expr = new ASTNode.BinaryExpr(expr, op.lexeme, parseUnary(), op.line, op.column);
        }
        return expr;
    }

    private ASTNode.Expr parseUnary() {
        if (match(TokenType.NOT, TokenType.MINUS)) {
            Token op = previous();
            return new ASTNode.UnaryExpr(op.lexeme, parseUnary(), op.line, op.column);
        }
        return parsePrimary();
    }

    private ASTNode.Expr parsePrimary() {
        if (match(TokenType.INT_LITERAL))  return new ASTNode.LiteralExpr("int", previous().lexeme, previous().line, previous().column);
        if (match(TokenType.TEXT_LITERAL)) return new ASTNode.LiteralExpr("text", previous().lexeme, previous().line, previous().column);
        if (match(TokenType.TRUE, TokenType.FALSE)) return new ASTNode.LiteralExpr("bool", previous().lexeme, previous().line, previous().column);
        if (match(TokenType.IDENTIFIER))   return new ASTNode.VarExpr(previous().lexeme, previous().line, previous().column);
        if (match(TokenType.LPAREN)) {
            ASTNode.Expr expr = parseOr();
            consume(TokenType.RPAREN, "Expected ')' after expression");
            return expr;
        }
        throw error(peek(), "Expected expression, found '" + peek().lexeme + "'");
    }

    // Helpers
    private boolean match(TokenType... types) {
        for (TokenType t : types) { if (check(t)) { advance(); return true; } }
        return false;
    }
    private boolean check(TokenType t) { return !isAtEnd() && peek().type == t; }
    private Token advance() { if (!isAtEnd()) current++; return previous(); }
    private boolean isAtEnd() { return peek().type == TokenType.EOF; }
    private Token peek() { return tokens.get(current); }
    private Token previous() { return tokens.get(current - 1); }

    private Token consume(TokenType t, String msg) {
        if (check(t)) return advance();
        throw error(peek(), msg);
    }

    private ParseError error(Token t, String msg) {
        String report = String.format("[SYNTAX ERROR] Line %d, Col %d: %s", t.line, t.column, msg);
        // Several unclosed blocks at end of file would repeat the same message.
        if (errors.isEmpty() || !errors.get(errors.size() - 1).equals(report)) errors.add(report);
        return new ParseError();
    }

    private boolean isTopLevelStart() {
        return check(TokenType.CHARACTER) || check(TokenType.LOCATION) || check(TokenType.SCENE);
    }

    /** Counts the '}' tokens ahead that have no '{' ahead to match them. */
    private int unmatchedClosers(boolean stopAtTopLevel) {
        int nested = 0, unmatched = 0;
        for (int i = current; i < tokens.size(); i++) {
            TokenType type = tokens.get(i).type;
            if (stopAtTopLevel && (type == TokenType.CHARACTER
                    || type == TokenType.LOCATION || type == TokenType.SCENE)) break;
            if (type == TokenType.LBRACE) nested++;
            if (type == TokenType.RBRACE) {
                if (nested > 0) nested--;
                else unmatched++;
            }
        }
        return unmatched;
    }

    /**
     * True at a 'scene' that shows an earlier '}' is missing. A scene that is
     * merely nested still has the enclosing block's '}' somewhere after it.
     */
    private boolean atUnclosedScene() {
        return check(TokenType.SCENE) && unmatchedClosers(false) == 0;
    }

    // Skips to the next declaration. A ';' may be inside a broken scene's body.
    private void synchronizeTopLevel(int declStart) {
        if (current == declStart) advance(); // always make progress, even on stray '}'
        while (!isAtEnd() && !isTopLevelStart()) advance();
    }

    /**
     * Skips to the next safe point after a statement error. A block that belongs
     * to the broken construct is skipped whole, so that its closing brace is not
     * mistaken for the end of the enclosing block.
     */
    private void synchronize() {
        if (isAtEnd() || atUnclosedScene()) return;
        switch (peek().type) {
            // Already at the next statement or the end of the block.
            case CHRIST, SPEAK, MOVE, IF, REPEAT, RBRACE -> { return; }
            default -> { }
        }
        if (!check(TokenType.LBRACE)) advance(); // always make progress
        while (!isAtEnd() && !atUnclosedScene()) {
            if (check(TokenType.LBRACE)) {
                skipBlock();
                if (match(TokenType.ELSE)) continue; // its else block goes too
                return;
            }
            if (previous().type == TokenType.SEMICOLON) return;
            switch (peek().type) {
                case CHRIST, SPEAK, MOVE, IF, REPEAT, RBRACE -> { return; }
                default -> advance();
            }
        }
    }

    private void skipBlock() {
        int depth = 0;
        do {
            TokenType type = advance().type;
            if (type == TokenType.LBRACE) depth++;
            if (type == TokenType.RBRACE) depth--;
        } while (depth > 0 && !isAtEnd() && !atUnclosedScene());
    }
}