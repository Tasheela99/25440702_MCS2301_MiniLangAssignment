
package minilang.exception;

public final class EvaluationException extends RuntimeException {

    public EvaluationException(String message) {
        super("RUNTIME ERROR: " + message);
    }
}
