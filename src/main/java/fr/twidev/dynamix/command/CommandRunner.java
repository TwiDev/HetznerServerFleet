package fr.twidev.dynamix.command;

/**
 * Runs commands on this machine.
 */
@FunctionalInterface
public interface CommandRunner {

    /**
     * Runs a command and waits for it to finish, whatever its exit code.
     *
     * @param command command to run
     * @return how the command ended
     * @throws CommandFailedException if the command cannot be started or does not finish in time
     */
    CommandResult run(Command command);

    /**
     * Runs a command that has to succeed.
     *
     * @param command command to run
     * @throws CommandFailedException if the command cannot run or exits with an error
     */
    default void runOrThrow(Command command) {
        CommandResult result = run(command);
        if (!result.isSuccess()) {
            throw new CommandFailedException(
                    "'%s' exited with code %d: %s".formatted(command, result.exitCode(), result.output()));
        }
    }
}
