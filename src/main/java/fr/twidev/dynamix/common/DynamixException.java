package fr.twidev.dynamix.common;

/**
 * An expected failure whose message can be shown to the operator as is.
 */
public class DynamixException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception without an underlying cause.
     *
     * @param message what went wrong, in words the operator understands
     */
    public DynamixException(String message) {
        super(message);
    }

    /**
     * Creates an exception caused by another one.
     *
     * @param message what went wrong, in words the operator understands
     * @param cause   original error, kept for the log
     */
    public DynamixException(String message, Throwable cause) {
        super(message, cause);
    }
}
