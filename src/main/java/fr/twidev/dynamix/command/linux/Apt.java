package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;

/** Packages, with {@code apt-get}. */
public final class Apt {

    private static final Command NON_INTERACTIVE = Command.of("env", "DEBIAN_FRONTEND=noninteractive", "apt-get");

    private Apt() {
    }

    /**
     * Reads the list of the available packages again.
     *
     * @return the command
     */
    public static Command update() {
        return NON_INTERACTIVE.with("update");
    }

    /**
     * Installs packages without asking any question.
     *
     * @param packages names of the packages
     * @return the command
     */
    public static Command install(String... packages) {
        return NON_INTERACTIVE.with("install", "--yes").with((Object[]) packages);
    }
}
