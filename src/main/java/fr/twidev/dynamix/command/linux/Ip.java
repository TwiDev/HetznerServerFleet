package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.network.GreTunnel;

import java.util.List;

/** Network interfaces, with {@code ip}. */
public final class Ip {

    private static final String PROGRAM = "ip";
    private static final int MAX_TTL = 255;

    private Ip() {
    }

    /**
     * Creates a tunnel, gives it its address and brings it up.
     *
     * @param tunnel end of the tunnel that belongs to the machine running the commands
     * @return the commands, in the order they have to run
     */
    public static List<Command> openTunnel(GreTunnel tunnel) {
        return List.of(
                Command.of(PROGRAM, "tunnel", "add", tunnel.device(), "mode", "gre",
                        "remote", tunnel.remote(), "local", tunnel.local(), "ttl", MAX_TTL),
                Command.of(PROGRAM, "addr", "add", tunnel.interfaceAddress(), "dev", tunnel.device()),
                Command.of(PROGRAM, "link", "set", "dev", tunnel.device(), "up"));
    }

    /**
     * Deletes a network interface, and the tunnel behind it.
     *
     * @param device name of the interface
     * @return the command, which fails if there is no such interface
     */
    public static Command deleteLink(String device) {
        return Command.of(PROGRAM, "link", "delete", device);
    }
}
