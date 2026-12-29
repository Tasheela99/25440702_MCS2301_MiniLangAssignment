
package minilang.lexer;

public enum TokenType {

    INTEGER,
    IDENTIFIER,

    TRUE,
    FALSE,
    LET,
    IN,
    FUN,
    IF,
    THEN,
    ELSE,

    AND,
    OR,
    NOT,
    XOR,
    MAX,

    PLUS,
    MINUS,
    STAR,
    SLASH,
    CARET,

    LESS,
    EQUAL,
    EQUAL_EQUAL,

    LEFT_PAREN,
    RIGHT_PAREN,
    COMMA,

    EOF
}
