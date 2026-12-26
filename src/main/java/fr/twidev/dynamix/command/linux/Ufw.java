package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.network.Port;

import java.util.Locale;

/** Firewall, with {@code ufw}. */
public final class Ufw {

    /** Package of the distribution that provides it. */
    public static final String PACKAGE = "ufw";

    private static final String PROGRAM = "ufw";
    private static final String ALLOW = "allow";
    private static final String TCP = "tcp";

    private Ufw() {
    }

    /** Side of the traffic, seen from the machine. */
    public enum Direction {

        /** Traffic coming to the machine. */
        INCOMING("in"),
        /** Traffic leaving the machine. */
        OUTGOING("out");

        private final String keyword;

        Direction(String keyword) {
            this.keyword = keyword;
        }
    }

    /** What happens to the traffic no rule is about. */
    public enum Policy {
        /** The traffic goes through. */
        ALLOW,
        /** The traffic is dropped. */
        DENY
    }

    /**
     * Decides what happens to the traffic no rule is about.
     *
     * @param direction side of the traffic
     * @param policy    what to do with it
     * @return the command
     */
    public static Command setDefault(Direction direction, Policy policy) {
        return Command.of(PROGRAM, "default", lowerCase(policy), lowerCase(direction));
    }

    /**
     * Opens a TCP port to a range of addresses.
     *
     * @param port   port to open
     * @param source addresses allowed to connect, or {@link Ipv4Subnet#EVERYWHERE}
     * @return the command
     */
    public static Command allowPort(Port port, Ipv4Subnet source) {
        return source.equals(Ipv4Subnet.EVERYWHERE)
                ? Command.of(PROGRAM, ALLOW, port + "/" + TCP)
                : Command.of(PROGRAM, ALLOW, "from", source, "to", "any", "port", port, "proto", TCP);
    }

    /**
     * Accepts the GRE tunnel coming from an address.
     *
     * @param source public address of the other end of the tunnel
     * @return the command
     */
    public static Command allowTunnelFrom(Ipv4Address source) {
        return Command.of(PROGRAM, ALLOW, "proto", "gre", "from", source);
    }

    /**
     * Accepts everything that goes through an interface in one direction.
     *
     * @param device    name of the interface
     * @param direction side of the traffic
     * @return the command
     */
    public static Command allowInterface(String device, Direction direction) {
        return Command.of(PROGRAM, ALLOW, direction.keyword, "on", device);
    }

    /**
     * Turns the firewall on, without asking for a confirmation.
     *
     * @return the command
     */
    public static Command enable() {
        return Command.of(PROGRAM, "--force", "enable");
    }

    private static String lowerCase(Enum<?> constant) {
        return constant.name().toLowerCase(Locale.ROOT);
    }
}
