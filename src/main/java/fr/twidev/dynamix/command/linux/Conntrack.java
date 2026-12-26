package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.network.GreTunnel;

import java.time.Duration;

/** Connection tracking, with {@code conntrack}. */
public final class Conntrack {

    private static final String PROGRAM = "/usr/sbin/conntrack";
    private static final String CREATE = "--create";
    private static final String DELETE = "--delete";
    /** The tunnels do not use GRE keys. */
    private static final String NO_KEY = "0x0";

    private Conntrack() {
    }

    /**
     * Declares the traffic of a tunnel as known, for the given time.
     *
     * @param tunnel  tunnel as seen from this machine
     * @param timeout time after which the traffic is forgotten if there is none
     * @return the command
     */
    public static Command track(GreTunnel tunnel, Duration timeout) {
        return flow(CREATE, tunnel).with("--timeout", timeout.toSeconds());
    }

    /**
     * Forgets what is known about the traffic of a tunnel.
     *
     * @param tunnel tunnel as seen from this machine
     * @return the command, which fails if nothing is known
     */
    public static Command forget(GreTunnel tunnel) {
        return flow(DELETE, tunnel);
    }

    private static Command flow(String action, GreTunnel tunnel) {
        return Command.of(PROGRAM, action, "--proto", "gre",
                "--src", tunnel.local(), "--srckey", NO_KEY,
                "--dst", tunnel.remote(), "--dstkey", NO_KEY);
    }
}
