import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Lexer {
    private final String source;
    private final int length;
    private int pos = 0;
    private int line = 1;
    private int col = 1;

    public final List<Token> tokens = new ArrayList<>();
    public final List<String> errors = new ArrayList<>();

    private static final Map<String, TokenType> KEYWORDS = new HashMap<>();
    static {
        KEYWORDS.put("character", TokenType.CHARACTER);
        KEYWORDS.put("location",  TokenType.LOCATION);
        KEYWORDS.put("scene",     TokenType.SCENE);
        KEYWORDS.put("at",        TokenType.AT);
        KEYWORDS.put("Christ",    TokenType.CHRIST); // case-sensitive
        KEYWORDS.put("int",       TokenType.INT);
        KEYWORDS.put("text",      TokenType.TEXT);
        KEYWORDS.put("bool",      TokenType.BOOL);
        KEYWORDS.put("speak",     TokenType.SPEAK);
        KEYWORDS.put("move",      TokenType.MOVE);
        KEYWORDS.put("to",        TokenType.TO);
        KEYWORDS.put("if",        TokenType.IF);
        KEYWORDS.put("else",      TokenType.ELSE);
        KEYWORDS.put("repeat",    TokenType.REPEAT);
        KEYWORDS.put("true",      TokenType.TRUE);
        KEYWORDS.put("false",     TokenType.FALSE);
        KEYWORDS.put("and",       TokenType.AND);
        KEYWORDS.put("or",        TokenType.OR);
        KEYWORDS.put("not",       TokenType.NOT);
    }

    public Lexer(String source) {
        this.source = source;
        this.length = source.length();
    }

    public List<Token> tokenize() {
        while (!isAtEnd()) {
            char c = peek();

            // 1. Whitespace
            if (c == ' ' || c == '\t' || c == '\r') {
                advance();
            } else if (c == '\n') {
                advanceLine();
            }
            // 2. Comments (// to end of line)
            else if (c == '/' && peekNext() == '/') {
                while (!isAtEnd() && peek() != '\n') {
                    advance();
                }
            }
            // 3. Identifiers & Keywords
            else if (isLetter(c) || c == '_') {
                scanIdentifierOrKeyword();
            }
            // 4. Integer literals
            else if (isDigit(c)) {
                scanNumber();
            }
            // 5. Text literals
            else if (c == '"') {
                scanString();
            }
            // 6. Operators & Delimiters
            else {
                scanOperatorOrDelimiter();
            }
        }

        tokens.add(new Token(TokenType.EOF, "", line, col));
        return tokens;
    }

    private void scanIdentifierOrKeyword() {
        int start = pos;
        int startLine = line;
        int startCol = col;

        while (!isAtEnd() && (isAlphaNumeric(peek()) || peek() == '_')) {
            advance();
        }

        String text = source.substring(start, pos);
        TokenType type = KEYWORDS.getOrDefault(text, TokenType.IDENTIFIER);
        tokens.add(new Token(type, text, startLine, startCol));
    }

    private void scanNumber() {
        int start = pos;
        int startLine = line;
        int startCol = col;

        while (!isAtEnd() && isDigit(peek())) {
            advance();
        }

        // Spec: contiguous digit sequence followed by letters or underscores is invalid
        if (!isAtEnd() && (isLetter(peek()) || peek() == '_')) {
            while (!isAtEnd() && (isAlphaNumeric(peek()) || peek() == '_')) {
                advance();
            }
            String bad = source.substring(start, pos);
            addError(startLine, startCol, "Invalid integer literal '" + bad + "'");
            return;
        }

        String num = source.substring(start, pos);
        tokens.add(new Token(TokenType.INT_LITERAL, num, startLine, startCol));
    }

    private void scanString() {
        int startLine = line;
        int startCol = col;
        advance(); // consume opening quote

        StringBuilder sb = new StringBuilder();
        while (!isAtEnd() && peek() != '"' && peek() != '\n') {
            char c = advance();
            if (c == '\\' && !isAtEnd()) {
                char next = peek();
                if (next == '"' || next == '\\') {
                    sb.append(advance());
                } else {
                    sb.append(c);
                }
            } else {
                sb.append(c);
            }
        }

        if (isAtEnd() || peek() == '\n') {
            addError(startLine, startCol, "Unterminated string literal");
            return;
        }

        advance(); // consume closing quote
        tokens.add(new Token(TokenType.TEXT_LITERAL, sb.toString(), startLine, startCol));
    }

    private void scanOperatorOrDelimiter() {
        int startLine = line;
        int startCol = col;
        char c = advance();

        switch (c) {
            case '+': addToken(TokenType.PLUS, "+", startLine, startCol); break;
            case '-': addToken(TokenType.MINUS, "-", startLine, startCol); break;
            case '*': addToken(TokenType.STAR, "*", startLine, startCol); break;
            case '/': addToken(TokenType.SLASH, "/", startLine, startCol); break;
            case ';': addToken(TokenType.SEMICOLON, ";", startLine, startCol); break;
            case ',': addToken(TokenType.COMMA, ",", startLine, startCol); break;
            case ':': addToken(TokenType.COLON, ":", startLine, startCol); break;
            case '(': addToken(TokenType.LPAREN, "(", startLine, startCol); break;
            case ')': addToken(TokenType.RPAREN, ")", startLine, startCol); break;
            case '{': addToken(TokenType.LBRACE, "{", startLine, startCol); break;
            case '}': addToken(TokenType.RBRACE, "}", startLine, startCol); break;
            case '=':
                if (match('=')) addToken(TokenType.EQ, "==", startLine, startCol);
                else addToken(TokenType.ASSIGN, "=", startLine, startCol);
                break;
            case '!':
                if (match('=')) addToken(TokenType.NEQ, "!=", startLine, startCol);
                else addError(startLine, startCol, "Unexpected character '!' (did you mean '!='?)");
                break;
            case '<':
                if (match('=')) addToken(TokenType.LTE, "<=", startLine, startCol);
                else addToken(TokenType.LT, "<", startLine, startCol);
                break;
            case '>':
                if (match('=')) addToken(TokenType.GTE, ">=", startLine, startCol);
                else addToken(TokenType.GT, ">", startLine, startCol);
                break;
            default:
                addError(startLine, startCol, "Unexpected character '" + c + "'");
                break;
        }
    }

    private void addToken(TokenType type, String lexeme, int l, int c) {
        tokens.add(new Token(type, lexeme, l, c));
    }

    private void addError(int l, int c, String msg) {
        errors.add(String.format("[LEXICAL ERROR] Line %d, Col %d: %s", l, c, msg));
    }

    private boolean isAtEnd() { return pos >= length; }
    private char peek() { return source.charAt(pos); }
    private char peekNext() { return (pos + 1 < length) ? source.charAt(pos + 1) : '\0'; }

    private char advance() {
        col++;
        return source.charAt(pos++);
    }

    private void advanceLine() {
        pos++;
        line++;
        col = 1;
    }

    private boolean match(char expected) {
        if (isAtEnd() || source.charAt(pos) != expected) return false;
        advance();
        return true;
    }

    private boolean isLetter(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }
    private boolean isDigit(char c) { return c >= '0' && c <= '9'; }
    private boolean isAlphaNumeric(char c) { return isLetter(c) || isDigit(c); }
}