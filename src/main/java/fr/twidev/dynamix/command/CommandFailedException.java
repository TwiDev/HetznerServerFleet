package fr.twidev.dynamix.command;

import fr.twidev.dynamix.common.DynamixException;

/**
 * A system command could not be started, timed out or returned an error.
 */
public class CommandFailedException extends DynamixException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception for a command that ran and failed, or took too long.
     *
     * @param message the command, and what happened to it
     */
    public CommandFailedException(String message) {
        super(message);
    }

    /**
     * Creates an exception for a command that could not run.
     *
     * @param message the command, and what happened to it
     * @param cause   what prevented the command from running
     */
    public CommandFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
