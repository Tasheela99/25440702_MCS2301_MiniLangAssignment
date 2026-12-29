
package minilang.exception;

public final class ParseException extends RuntimeException {

    public ParseException(int line, int column, String expected) {
        super("PARSE ERROR at " + line + ":" + column
                + ": expected " + expected);
    }
}
