package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;

/** Behaviour of the script a list of commands ends up in. */
public final class Shell {

    private Shell() {
    }

    /**
     * Stops the script at the first command that fails.
     *
     * @return the command, to put before the others
     */
    public static Command stopOnError() {
        return Command.of("set", "-e");
    }
}
