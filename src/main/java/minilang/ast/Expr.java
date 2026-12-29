
package minilang.ast;

public sealed interface Expr permits
        Expr.IntLiteral,
        Expr.BoolLiteral,
        Expr.Variable,
        Expr.Binary,
        Expr.Not,
        Expr.Let,
        Expr.If,
        Expr.FunctionDef,
        Expr.Call,
        Expr.Max {

    record IntLiteral(
            int value
    ) implements Expr {
    }

    record BoolLiteral(
            boolean value
    ) implements Expr {
    }

    record Variable(
            String name
    ) implements Expr {
    }

    record Binary(
            BinaryOperator operator,
            Expr left,
            Expr right
    ) implements Expr {
    }

    record Not(
            Expr operand
    ) implements Expr {
    }

    record Let(
            String name,
            Expr value,
            Expr body
    ) implements Expr {
    }

    record If(
            Expr condition,
            Expr thenBranch,
            Expr elseBranch
    ) implements Expr {
    }

    record FunctionDef(
            String name,
            String parameter,
            Expr functionBody,
            Expr body
    ) implements Expr {
    }

    record Call(
            String name,
            Expr argument
    ) implements Expr {
    }

    record Max(
            Expr left,
            Expr right
    ) implements Expr {
    }
}
