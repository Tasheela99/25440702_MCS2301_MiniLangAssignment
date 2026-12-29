
package minilang.lexer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import minilang.exception.ParseException;

public final class Lexer {

    private static final Map<String, TokenType> KEYWORDS = Map.ofEntries(
            Map.entry("true", TokenType.TRUE),
            Map.entry("false", TokenType.FALSE),
            Map.entry("let", TokenType.LET),
            Map.entry("in", TokenType.IN),
            Map.entry("fun", TokenType.FUN),
            Map.entry("if", TokenType.IF),
            Map.entry("then", TokenType.THEN),
            Map.entry("else", TokenType.ELSE),
            Map.entry("and", TokenType.AND),
            Map.entry("or", TokenType.OR),
            Map.entry("not", TokenType.NOT),
            Map.entry("xor", TokenType.XOR),
            Map.entry("max", TokenType.MAX)
    );

    private final String source;

    private int current;
    private int line = 1;
    private int column = 1;

    public Lexer(String source) {
        this.source = source.replace("\r\n", "\n")
                .replace('\r', '\n');
    }

    public List<Token> tokenize() {
        current = 0;
        line = 1;
        column = 1;

        List<Token> tokens = new ArrayList<>();

        while (!isAtEnd()) {
            skipIgnored();

            if (!isAtEnd()) {
                tokens.add(scanToken());
            }
        }

        tokens.add(new Token(
                TokenType.EOF,
                "",
                line,
                column
        ));

        return List.copyOf(tokens);
    }

    private Token scanToken() {
        int start = current;
        int startLine = line;
        int startColumn = column;

        char c = advance();

        TokenType type = switch (c) {
            case '+' -> TokenType.PLUS;
            case '-' -> TokenType.MINUS;
            case '*' -> TokenType.STAR;
            case '/' -> TokenType.SLASH;
            case '^' -> TokenType.CARET;
            case '<' -> TokenType.LESS;

            case '=' -> match('=')
                    ? TokenType.EQUAL_EQUAL
                    : TokenType.EQUAL;

            case '(' -> TokenType.LEFT_PAREN;
            case ')' -> TokenType.RIGHT_PAREN;
            case ',' -> TokenType.COMMA;

            default -> {
                if (isDigit(c)) {
                    while (!isAtEnd() && isDigit(peek())) {
                        advance();
                    }

                    yield TokenType.INTEGER;
                }

                if (isLetter(c)) {
                    while (!isAtEnd() && isIdentifierPart(peek())) {
                        advance();
                    }

                    String word = source.substring(start, current);

                    yield KEYWORDS.getOrDefault(
                            word,
                            TokenType.IDENTIFIER
                    );
                }

                throw new ParseException(
                        startLine,
                        startColumn,
                        "valid token"
                );
            }
        };

        return new Token(
                type,
                source.substring(start, current),
                startLine,
                startColumn
        );
    }

    private void skipIgnored() {
        while (!isAtEnd()) {
            char c = peek();

            if (Character.isWhitespace(c)) {
                advance();

            } else if (c == '#') {
                while (!isAtEnd() && peek() != '\n') {
                    advance();
                }

            } else {
                break;
            }
        }
    }

    private boolean match(char expected) {
        if (isAtEnd() || peek() != expected) {
            return false;
        }

        advance();

        return true;
    }

    private char advance() {
        char c = source.charAt(current++);

        if (c == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }

        return c;
    }

    private char peek() {
        return source.charAt(current);
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z')
                || (c >= 'A' && c <= 'Z');
    }

    private static boolean isIdentifierPart(char c) {
        return isLetter(c)
                || isDigit(c)
                || c == '_';
    }
}
