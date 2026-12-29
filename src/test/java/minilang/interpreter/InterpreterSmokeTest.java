
package minilang.interpreter;

import minilang.ast.BinaryOperator;
import static minilang.ast.BinaryOperator.ADD;
import static minilang.ast.BinaryOperator.AND;
import static minilang.ast.BinaryOperator.DIVIDE;
import static minilang.ast.BinaryOperator.EQUALS;
import static minilang.ast.BinaryOperator.MULTIPLY;
import static minilang.ast.BinaryOperator.OR;
import static minilang.ast.BinaryOperator.POWER;
import static minilang.ast.BinaryOperator.SUBTRACT;
import static minilang.ast.BinaryOperator.XOR;
import minilang.ast.Expr;
import minilang.exception.EvaluationException;

public final class InterpreterSmokeTest {

    public static void main(String[] args) {

        assertValue(
                bin(
                        SUBTRACT,
                        bin(
                                SUBTRACT,
                                bin(
                                        POWER,
                                        num(2),
                                        bin(POWER, num(3), num(2))
                                ),
                                num(4)
                        ),
                        bin(MULTIPLY, num(1), num(2))
                ),
                "506"
        );

        assertValue(
                bin(
                        MULTIPLY,
                        new Expr.Max(
                                bin(ADD, num(1), num(2)),
                                num(3)
                        ),
                        num(2)
                ),
                "6"
        );

        assertValue(
                bin(
                        OR,
                        bool(true),
                        bin(
                                XOR,
                                bool(false),
                                bin(AND, bool(true), bool(false))
                        )
                ),
                "true"
        );

        assertValue(
                bin(
                        DIVIDE,
                        bin(SUBTRACT, num(0), num(7)),
                        num(2)
                ),
                "-3"
        );

        assertValue(
                new Expr.Let(
                        "x",
                        num(10),
                        bin(ADD, var("x"), num(5))
                ),
                "15"
        );

        assertValue(
                new Expr.FunctionDef(
                        "f",
                        "n",
                        bin(MULTIPLY, var("n"), num(2)),
                        new Expr.Call("f", num(5))
                ),
                "10"
        );

        assertValue(
                new Expr.Let(
                        "rate",
                        num(3),
                        new Expr.FunctionDef(
                                "scale",
                                "n",
                                bin(
                                        MULTIPLY,
                                        var("n"),
                                        var("rate")
                                ),
                                new Expr.Let(
                                        "rate",
                                        num(10),
                                        new Expr.Call("scale", num(2))
                                )
                        )
                ),
                "6"
        );

        assertValue(
                new Expr.If(
                        bool(false),
                        bin(DIVIDE, num(1), num(0)),
                        num(4)
                ),
                "4"
        );

        assertValue(
                bin(
                        AND,
                        bool(false),
                        bin(
                                EQUALS,
                                bin(DIVIDE, num(1), num(0)),
                                num(0)
                        )
                ),
                "false"
        );

        assertValue(
                bin(
                        OR,
                        bool(true),
                        bin(
                                EQUALS,
                                bin(DIVIDE, num(1), num(0)),
                                num(0)
                        )
                ),
                "true"
        );

        assertError(
                bin(DIVIDE, num(10), num(0)),
                "RUNTIME ERROR: Division by zero"
        );

        assertError(
                bin(
                        POWER,
                        num(2),
                        bin(SUBTRACT, num(0), num(1))
                ),
                "RUNTIME ERROR: Negative exponent"
        );

        System.out.println(
                "Interpreter smoke tests passed."
        );
    }

    private static Expr num(int value) {
        return new Expr.IntLiteral(value);
    }

    private static Expr bool(boolean value) {
        return new Expr.BoolLiteral(value);
    }

    private static Expr var(String name) {
        return new Expr.Variable(name);
    }

    private static Expr bin(
            BinaryOperator operator,
            Expr left,
            Expr right
    ) {
        return new Expr.Binary(
                operator,
                left,
                right
        );
    }

    private static void assertValue(
            Expr expr,
            String expected
    ) {
        String actual = new Interpreter()
                .evaluate(expr)
                .toString();

        if (!expected.equals(actual)) {

            throw new AssertionError(
                    "Expected " + expected
                            + " but found " + actual
            );
        }

        System.out.println(actual);
    }

    private static void assertError(
            Expr expr,
            String expected
    ) {
        try {
            new Interpreter().evaluate(expr);

            throw new AssertionError(
                    "Expected runtime error"
            );

        } catch (EvaluationException e) {

            if (!expected.equals(e.getMessage())) {
                throw new AssertionError(
                        e.getMessage()
                );
            }

            System.out.println(e.getMessage());
        }
    }
}
