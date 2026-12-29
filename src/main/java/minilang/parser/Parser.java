
package minilang.parser;

import java.util.List;

import minilang.ast.BinaryOperator;
import minilang.ast.Expr;
import minilang.exception.ParseException;
import minilang.lexer.Token;
import minilang.lexer.TokenType;
import static minilang.lexer.TokenType.AND;
import static minilang.lexer.TokenType.CARET;
import static minilang.lexer.TokenType.COMMA;
import static minilang.lexer.TokenType.ELSE;
import static minilang.lexer.TokenType.EOF;
import static minilang.lexer.TokenType.EQUAL;
import static minilang.lexer.TokenType.EQUAL_EQUAL;
import static minilang.lexer.TokenType.FALSE;
import static minilang.lexer.TokenType.FUN;
import static minilang.lexer.TokenType.IDENTIFIER;
import static minilang.lexer.TokenType.IF;
import static minilang.lexer.TokenType.IN;
import static minilang.lexer.TokenType.INTEGER;
import static minilang.lexer.TokenType.LEFT_PAREN;
import static minilang.lexer.TokenType.LESS;
import static minilang.lexer.TokenType.LET;
import static minilang.lexer.TokenType.MAX;
import static minilang.lexer.TokenType.MINUS;
import static minilang.lexer.TokenType.NOT;
import static minilang.lexer.TokenType.OR;
import static minilang.lexer.TokenType.PLUS;
import static minilang.lexer.TokenType.RIGHT_PAREN;
import static minilang.lexer.TokenType.SLASH;
import static minilang.lexer.TokenType.STAR;
import static minilang.lexer.TokenType.THEN;
import static minilang.lexer.TokenType.TRUE;
import static minilang.lexer.TokenType.XOR;

public final class Parser {

    private final List<Token> tokens;
    private int current;

    public Parser(List<Token> tokens) {
        this.tokens = List.copyOf(tokens);

        if (this.tokens.isEmpty()
                || this.tokens.get(this.tokens.size() - 1).type() != EOF) {

            throw new IllegalArgumentException(
                    "Token list must end with EOF"
            );
        }
    }

    public Expr parse() {
        current = 0;

        Expr expression = parseExpression();

        expect(EOF, "EOF");

        return expression;
    }

    private Expr parseExpression() {
        if (match(LET)) {
            return parseLet();
        }

        if (match(IF)) {
            return parseIf();
        }

        return parseOr();
    }

    private Expr parseLet() {
        if (match(FUN)) {
            String name = expect(
                    IDENTIFIER, "identifier"
            ).lexeme();

            expect(LEFT_PAREN, "(");

            String parameter = expect(
                    IDENTIFIER, "identifier"
            ).lexeme();

            expect(RIGHT_PAREN, ")");
            expect(EQUAL, "=");

            Expr functionBody = parseExpression();

            expect(IN, "in");

            Expr body = parseExpression();

            return new Expr.FunctionDef(
                    name,
                    parameter,
                    functionBody,
                    body
            );
        }

        String name = expect(
                IDENTIFIER, "identifier"
        ).lexeme();

        expect(EQUAL, "=");

        Expr value = parseExpression();

        expect(IN, "in");

        Expr body = parseExpression();

        return new Expr.Let(
                name,
                value,
                body
        );
    }

    private Expr parseIf() {
        Expr condition = parseExpression();

        expect(THEN, "then");

        Expr thenBranch = parseExpression();

        expect(ELSE, "else");

        Expr elseBranch = parseExpression();

        return new Expr.If(
                condition,
                thenBranch,
                elseBranch
        );
    }

    private Expr parseOr() {
        Expr left = parseXor();

        while (match(OR)) {
            left = new Expr.Binary(
                    BinaryOperator.OR,
                    left,
                    parseXor()
            );
        }

        return left;
    }

    private Expr parseXor() {
        Expr left = parseAnd();

        while (match(XOR)) {
            left = new Expr.Binary(
                    BinaryOperator.XOR,
                    left,
                    parseAnd()
            );
        }

        return left;
    }

    private Expr parseAnd() {
        Expr left = parseNot();

        while (match(AND)) {
            left = new Expr.Binary(
                    BinaryOperator.AND,
                    left,
                    parseNot()
            );
        }

        return left;
    }

    private Expr parseNot() {
        if (match(NOT)) {
            return new Expr.Not(parseNot());
        }

        return parseComparison();
    }

    private Expr parseComparison() {
        Expr left = parseAdd();

        if (match(LESS)) {
            return new Expr.Binary(
                    BinaryOperator.LESS_THAN,
                    left,
                    parseAdd()
            );
        }

        if (match(EQUAL_EQUAL)) {
            return new Expr.Binary(
                    BinaryOperator.EQUALS,
                    left,
                    parseAdd()
            );
        }

        return left;
    }

    private Expr parseAdd() {
        Expr left = parseMultiply();

        while (match(PLUS, MINUS)) {

            TokenType operator = previous().type();

            BinaryOperator op = operator == PLUS
                    ? BinaryOperator.ADD
                    : BinaryOperator.SUBTRACT;

            left = new Expr.Binary(
                    op,
                    left,
                    parseMultiply()
            );
        }

        return left;
    }

    private Expr parseMultiply() {
        Expr left = parsePower();

        while (match(STAR, SLASH)) {

            TokenType operator = previous().type();

            BinaryOperator op = operator == STAR
                    ? BinaryOperator.MULTIPLY
                    : BinaryOperator.DIVIDE;

            left = new Expr.Binary(
                    op,
                    left,
                    parsePower()
            );
        }

        return left;
    }

    private Expr parsePower() {
        Expr left = parseAtom();

        if (match(CARET)) {
            return new Expr.Binary(
                    BinaryOperator.POWER,
                    left,
                    parsePower()
            );
        }

        return left;
    }

    private Expr parseAtom() {
        if (match(INTEGER)) {
            Token token = previous();

            try {
                return new Expr.IntLiteral(
                        Integer.parseInt(token.lexeme())
                );
            } catch (NumberFormatException e) {
                throw new ParseException(
                        token.line(),
                        token.column(),
                        "32-bit integer"
                );
            }
        }

        if (match(TRUE)) {
            return new Expr.BoolLiteral(true);
        }

        if (match(FALSE)) {
            return new Expr.BoolLiteral(false);
        }

        if (match(IDENTIFIER)) {
            String name = previous().lexeme();

            if (match(LEFT_PAREN)) {
                Expr argument = parseExpression();

                expect(RIGHT_PAREN, ")");

                return new Expr.Call(
                        name,
                        argument
                );
            }

            return new Expr.Variable(name);
        }

        if (match(MAX)) {
            expect(LEFT_PAREN, "(");

            Expr left = parseExpression();

            expect(COMMA, ",");

            Expr right = parseExpression();

            expect(RIGHT_PAREN, ")");

            return new Expr.Max(left, right);
        }

        if (match(LEFT_PAREN)) {
            Expr expression = parseExpression();

            expect(RIGHT_PAREN, ")");

            return expression;
        }

        throw error("expression");
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (peek().type() == type) {
                current++;
                return true;
            }
        }

        return false;
    }

    private Token expect(
            TokenType type,
            String expected
    ) {
        if (peek().type() != type) {
            throw error(expected);
        }

        return tokens.get(current++);
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private ParseException error(String expected) {
        Token token = peek();

        return new ParseException(
                token.line(),
                token.column(),
                expected
        );
    }
}
