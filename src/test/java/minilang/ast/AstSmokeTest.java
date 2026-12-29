
package minilang.ast;

import static minilang.ast.BinaryOperator.ADD;
import static minilang.ast.BinaryOperator.AND;
import static minilang.ast.BinaryOperator.LESS_THAN;
import static minilang.ast.BinaryOperator.MULTIPLY;
import static minilang.ast.BinaryOperator.OR;
import static minilang.ast.BinaryOperator.POWER;
import static minilang.ast.BinaryOperator.SUBTRACT;
import static minilang.ast.BinaryOperator.XOR;

public final class AstSmokeTest {

    public static void main(String[] args) {

        Expr exponent = binary(
                SUBTRACT,
                binary(
                        SUBTRACT,
                        binary(
                                POWER,
                                num(2),
                                binary(POWER, num(3), num(2))
                        ),
                        num(4)
                ),
                binary(MULTIPLY, num(1), num(2))
        );

        assertAst(
                "(- (- (^ 2 (^ 3 2)) 4) (* 1 2))",
                exponent
        );

        Expr max = binary(
                MULTIPLY,
                new Expr.Max(
                        binary(ADD, num(1), num(2)),
                        num(3)
                ),
                num(2)
        );

        assertAst(
                "(* (max (+ 1 2) 3) 2)",
                max
        );

        Expr bool = binary(
                OR,
                new Expr.BoolLiteral(true),
                binary(
                        XOR,
                        new Expr.BoolLiteral(false),
                        binary(
                                AND,
                                new Expr.BoolLiteral(true),
                                new Expr.BoolLiteral(false)
                        )
                )
        );

        assertAst(
                "(or true (xor false (and true false)))",
                bool
        );

        Expr let = new Expr.Let(
                "x",
                num(10),
                new Expr.If(
                        new Expr.Not(
                                binary(
                                        LESS_THAN,
                                        new Expr.Variable("x"),
                                        num(5)
                                )
                        ),
                        new Expr.Variable("x"),
                        num(0)
                )
        );

        assertAst(
                "(let x 10 (if (not (< x 5)) x 0))",
                let
        );

        Expr function = new Expr.FunctionDef(
                "double",
                "n",
                binary(
                        MULTIPLY,
                        new Expr.Variable("n"),
                        num(2)
                ),
                new Expr.Call(
                        "double",
                        num(5)
                )
        );

        assertAst(
                "(fun double n (* n 2) (call double 5))",
                function
        );

        System.out.println("AST smoke tests passed.");
    }

    private static Expr.IntLiteral num(int value) {
        return new Expr.IntLiteral(value);
    }

    private static Expr.Binary binary(
            BinaryOperator operator,
            Expr left,
            Expr right
    ) {
        return new Expr.Binary(operator, left, right);
    }

    private static void assertAst(
            String expected,
            Expr expr
    ) {
        String actual = AstPrinter.print(expr);

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    "Expected: " + expected
                            + "\nActual: " + actual
            );
        }

        System.out.println(actual);
    }
}
