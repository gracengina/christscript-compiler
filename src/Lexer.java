import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Lexer {
    private final String source;
    private final int length;
    private int pos = 0;
    private int line = 1;
    private int col = 1; //Tracks the position for error messages

    public final List<Token> tokens = new ArrayList<>();
    public final List<String> errors = new ArrayList<>();

    private static final Map<String, TokenType> KEYWORDS = new HashMap<>();
    static {
        //Reads sourec text one character at a time and turns it into a list of tokens 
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
//Source is the whole program as one string
    public Lexer(String source) {
        this.source = source.startsWith("\ufeff") ? source.substring(1) : source;
        this.length = this.source.length();
    }

    public List<Token> tokenize() {
        while (!isAtEnd()) {
            char c = peek(); //peak looks ahead without consuming

            // Whitespace, tabs and newlines are skipped
            if (c == ' ' || c == '\t') {
                advance();
            } else if (c == '\r') {
                if (peekNext() == '\n') {
                    advance();
                } else {
                    advanceLine();
                }
            } else if (c == '\n') {
                advanceLine();//Moves to the next Line
            }
            // Skips the rest of the line
            else if (c == '/' && peekNext() == '/') {// PeekNext looks ahead without consuming
                while (!isAtEnd() && peek() != '\n') {
                    advance();//Consumes a character and moves the colum
                }
            }
            // Identifiers & Keywords since a leeter or _ starts a word
            else if (isLetter(c) || c == '_') {
                scanIdentifierOrKeyword();
            }
            // Integer literals
            else if (isDigit(c)) {
                scanNumber();
            }
            // Text literals since " starts a string
            else if (c == '"') {
                scanString();
            }
            // Operators & Delimiters
            else {
                scanOperatorOrDelimiter();
            }
        }

        tokens.add(new Token(TokenType.EOF, "", line, col));
        return tokens;
    }

    //Reads whole word first then checks the map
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

        // Contiguous digit sequence followed by letters or underscores is invalid
        if (!isAtEnd() && (isLetter(peek()) || peek() == '_')) {
            while (!isAtEnd() && (isAlphaNumeric(peek()) || peek() == '_')) {
                advance();
            }
            String bad = source.substring(start, pos);
            addError(startLine, startCol, "Invalid integer literal '" + bad + "'");
            return;
        }

        String num = source.substring(start, pos);
        try {
            Integer.parseInt(num);
        } catch (NumberFormatException e) {
            if (num.equals("2147483648")) {
                tokens.add(new Token(TokenType.INT_LITERAL, num, startLine, startCol));
                return;
            }
            addError(startLine, startCol, "Integer literal '" + num + "' exceeds 32-bit signed int range");
            return;
        }
        tokens.add(new Token(TokenType.INT_LITERAL, num, startLine, startCol));
    }

private void scanString() {
        int startLine = line;
        int startCol = col;
        advance(); // consume opening quote

        StringBuilder sb = new StringBuilder();
        boolean hadInvalidEscape = false;

        while (!isAtEnd() && peek() != '"' && peek() != '\n') {
            int escLine = line;
            int escCol = col;
            char c = advance();

            if (c == '\\') {
                if (isAtEnd() || peek() == '\n') {
                    addError(startLine, startCol, "Unterminated string literal");
                    return;
                }
                char next = peek();
                if (next == '"' || next == '\\') {
                    sb.append(advance());
                } else {
                    advance(); // consume the invalid escaped character
                    addError(escLine, escCol, "Invalid escape sequence '\\" + next + "'");
                    hadInvalidEscape = true;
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
        if (!hadInvalidEscape) {
            tokens.add(new Token(TokenType.TEXT_LITERAL, sb.toString(), startLine, startCol));
        }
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
            case '=': //= to look one character ahead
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
    //AddToken records results
    private void addToken(TokenType type, String lexeme, int l, int c) {
        tokens.add(new Token(type, lexeme, l, c));
    }
    //Records results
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