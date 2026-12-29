
package minilang.exception;

public final class TypeException extends RuntimeException {

    public TypeException(String message) {
        super("TYPE ERROR: " + message);
    }
}
