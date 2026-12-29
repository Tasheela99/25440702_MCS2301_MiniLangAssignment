
package minilang.interpreter;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;

import minilang.ast.BinaryOperator;
import minilang.ast.Expr;
import minilang.environment.RuntimeEnvironment;
import minilang.exception.EvaluationException;

public final class Interpreter {

    private final ScopeMode scopeMode;

    private final Set<Value.FunctionValue> activeFunctions = Collections.newSetFromMap(
            new IdentityHashMap<>());

    public Interpreter() {
        this(ScopeMode.STATIC);
    }

    public Interpreter(ScopeMode scopeMode) {
        this.scopeMode = Objects.requireNonNull(
                scopeMode,
                "scopeMode");
    }

    public Value evaluate(Expr expression) {
        activeFunctions.clear();

        return eval(
                expression,
                RuntimeEnvironment.empty());
    }

    private Value eval(
            Expr expr,
            RuntimeEnvironment env) {

        if (expr instanceof Expr.IntLiteral literal) {

            return new Value.IntValue(
                    literal.value());
        }

        if (expr instanceof Expr.BoolLiteral literal) {

            return new Value.BoolValue(
                    literal.value());
        }

        if (expr instanceof Expr.Variable variable) {

            Value value = resolve(
                    variable.name(),
                    env);

            if (value instanceof Value.FunctionValue) {
                throw new EvaluationException(
                        "Function cannot be used as a value: "
                                + variable.name());
            }

            return value;
        }

        if (expr instanceof Expr.Binary binary) {

            return evalBinary(binary, env);
        }

        if (expr instanceof Expr.Not not) {

            return new Value.BoolValue(
                    !asBool(
                            eval(not.operand(), env),
                            "Operator not"));
        }

        if (expr instanceof Expr.Let let) {

            Value value = eval(
                    let.value(),
                    env);

            return eval(
                    let.body(),
                    env.bind(let.name(), value));
        }

        if (expr instanceof Expr.If conditional) {

            boolean condition = asBool(
                    eval(conditional.condition(), env),
                    "If condition");

            return condition
                    ? eval(conditional.thenBranch(), env)
                    : eval(conditional.elseBranch(), env);
        }

        if (expr instanceof Expr.FunctionDef function) {

            Value.FunctionValue closure = new Value.FunctionValue(
                    function.parameter(),
                    function.functionBody(),
                    env);

            return eval(
                    function.body(),
                    env.bind(function.name(), closure));
        }

        if (expr instanceof Expr.Call call) {

            Value callee = resolve(
                    call.name(),
                    env);

            if (!(callee instanceof Value.FunctionValue function)) {

                throw new EvaluationException(
                        "Not a function: " + call.name());
            }

            Value argument = eval(
                    call.argument(),
                    env);

            asInt(
                    argument,
                    "Argument of " + call.name());

            RuntimeEnvironment baseEnv = scopeMode == ScopeMode.STATIC
                        ? function.closure()
                        : env;

            RuntimeEnvironment callEnv = baseEnv.bind(
                    function.parameter(),
                    argument);

            if (!activeFunctions.add(function)) {

                    throw new EvaluationException(
                            "Recursive function call: " + call.name());
            }

            try {
                    Value result = eval(
                            function.body(),
                            callEnv);

                    asInt(
                            result,
                            "Return value of " + call.name());

                    return result;

            } finally {
                    activeFunctions.remove(function);
            }
        }

        if (expr instanceof Expr.Max max) {

            int left = asInt(
                    eval(max.left(), env),
                    "First argument of max");

            int right = asInt(
                    eval(max.right(), env),
                    "Second argument of max");

            return new Value.IntValue(
                    Math.max(left, right));
        }

        throw new IllegalArgumentException(
                "Unsupported expression: " + expr);
    }

    private Value evalBinary(
            Expr.Binary binary,
            RuntimeEnvironment env) {

        Value left = eval(
                binary.left(),
                env);

        BinaryOperator operator = binary.operator();

        String context = "Operator " + operator.symbol();

        if (operator == BinaryOperator.AND) {

            return new Value.BoolValue(
                    asBool(left, context)
                            && asBool(
                                    eval(binary.right(), env),
                                    context));
        }

        if (operator == BinaryOperator.OR) {

            return new Value.BoolValue(
                    asBool(left, context)
                            || asBool(
                                    eval(binary.right(), env),
                                    context));
        }

        Value right = eval(
                binary.right(),
                env);

        if (operator == BinaryOperator.XOR) {

            return new Value.BoolValue(
                    asBool(left, context)
                            ^ asBool(right, context));
        }

        int a = asInt(left, context);
        int b = asInt(right, context);

        return switch (operator) {

            case ADD ->
                new Value.IntValue(a + b);

            case SUBTRACT ->
                new Value.IntValue(a - b);

            case MULTIPLY ->
                new Value.IntValue(a * b);

            case DIVIDE ->
                new Value.IntValue(divide(a, b));

            case POWER ->
                new Value.IntValue(power(a, b));

            case LESS_THAN ->
                new Value.BoolValue(a < b);

            case EQUALS ->
                new Value.BoolValue(a == b);

            case AND, OR, XOR ->
                throw new IllegalStateException(
                        "Boolean operator already handled");
        };
    }

    private int divide(
            int dividend,
            int divisor) {
        if (divisor == 0) {
            throw new EvaluationException(
                    "Division by zero");
        }

        return dividend / divisor;
    }

    private int power(
            int base,
            int exponent) {
        if (exponent < 0) {
            throw new EvaluationException(
                    "Negative exponent");
        }

        int result = 1;

        while (exponent > 0) {

            if (exponent % 2 == 1) {
                result *= base;
            }

            exponent /= 2;

            if (exponent > 0) {
                base *= base;
            }
        }

        return result;
    }

    private Value resolve(
            String name,
            RuntimeEnvironment env) {

        return env.lookup(name)
                .orElseThrow(() -> new EvaluationException(
                        "Undeclared name: " + name));
    }

    private int asInt(
            Value value,
            String context) {
        if (value instanceof Value.IntValue integer) {
            return integer.value();
        }

        throw new EvaluationException(
                context + ": expected int");
    }

    private boolean asBool(
            Value value,
            String context) {
        if (value instanceof Value.BoolValue bool) {
            return bool.value();
        }

        throw new EvaluationException(
                context + ": expected bool");
    }
}
