package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.network.Ipv4Address;

/** Address translation, with {@code iptables}. */
public final class Iptables {

    private static final String PROGRAM = "/usr/sbin/iptables";
    private static final String APPEND = "--append";
    private static final String DELETE = "--delete";

    private Iptables() {
    }

    /**
     * Sends what enters through an interface to another address.
     *
     * @param device      interface the traffic comes from
     * @param destination address the traffic was meant for
     * @param target      address that receives it instead
     */
    public record Redirect(String device, Ipv4Address destination, Ipv4Address target) {
    }

    /**
     * Starts redirecting some traffic.
     *
     * @param redirect traffic to redirect
     * @return the command
     */
    public static Command add(Redirect redirect) {
        return rule(APPEND, redirect);
    }

    /**
     * Stops redirecting some traffic.
     *
     * @param redirect redirection, exactly as it was added
     * @return the command, which fails if there is no such redirection
     */
    public static Command remove(Redirect redirect) {
        return rule(DELETE, redirect);
    }

    private static Command rule(String action, Redirect redirect) {
        return Command.of(PROGRAM, "--table", "nat", action, "PREROUTING",
                "--in-interface", redirect.device(),
                "--destination", redirect.destination(),
                "--jump", "DNAT", "--to-destination", redirect.target());
    }
}
