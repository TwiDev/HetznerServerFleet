package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;

/** Services, with {@code systemctl}. */
public final class Systemctl {

    private static final String PROGRAM = "systemctl";

    private Systemctl() {
    }

    /**
     * Starts a service with the machine.
     *
     * @param service name of the service
     * @return the command
     */
    public static Command enable(String service) {
        return Command.of(PROGRAM, "enable", service);
    }

    /**
     * Stops a service and starts it again, or just starts it if it is not running.
     *
     * @param service name of the service
     * @return the command
     */
    public static Command restart(String service) {
        return Command.of(PROGRAM, "restart", service);
    }
}
