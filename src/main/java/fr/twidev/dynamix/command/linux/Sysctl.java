package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.RemotePath;

/** Kernel settings, with {@code sysctl}. */
public final class Sysctl {

    private Sysctl() {
    }

    /**
     * Applies the settings of a file.
     *
     * @param file file with one setting per line
     * @return the command
     */
    public static Command load(RemotePath file) {
        return Command.of("sysctl", "--load=" + file);
    }
}
