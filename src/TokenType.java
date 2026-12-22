public enum TokenType {
    // Keywords (19 total)
    CHARACTER, LOCATION, SCENE, AT, CHRIST,
    INT, TEXT, BOOL,
    SPEAK, MOVE, TO,
    IF, ELSE, REPEAT,
    TRUE, FALSE,
    AND, OR, NOT,

    // Identifiers & Literals
    IDENTIFIER,
    INT_LITERAL,
    TEXT_LITERAL,

    // Arithmetic & Relational Operators
    PLUS, MINUS, STAR, SLASH,
    ASSIGN,         // =
    EQ, NEQ,        // ==, !=
    LT, GT, LTE, GTE, // <, >, <=, >=

    // Delimiters
    SEMICOLON, COMMA, COLON,
    LPAREN, RPAREN,
    LBRACE, RBRACE,

    // End of file
    EOF
}