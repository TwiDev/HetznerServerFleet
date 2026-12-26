package fr.twidev.dynamix.command;

/**
 * Outcome of a finished process.
 *
 * @param exitCode exit code of the process
 * @param output   merged standard output and standard error
 */
public record CommandResult(int exitCode, String output) {

    /**
     * Tells whether the command succeeded, which programs report with the exit code 0.
     *
     * @return whether the exit code is 0
     */
    public boolean isSuccess() {
        return exitCode == 0;
    }
}
