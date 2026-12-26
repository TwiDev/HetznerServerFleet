package fr.twidev.dynamix.cli;

/**
 * A command was given the wrong arguments. The shell answers with the usage of the command.
 */
public class UsageException extends RuntimeException {

    /** Creates the exception. */
    public UsageException() {
    }

    private static final long serialVersionUID = 1L;
}
