
package minilang.ast;

public enum BinaryOperator {

    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("*"),
    DIVIDE("/"),
    POWER("^"),
    LESS_THAN("<"),
    EQUALS("=="),
    AND("and"),
    OR("or"),
    XOR("xor");

    private final String symbol;

    BinaryOperator(String symbol) {
        this.symbol = symbol;
    }

    public String symbol() {
        return symbol;
    }
}
