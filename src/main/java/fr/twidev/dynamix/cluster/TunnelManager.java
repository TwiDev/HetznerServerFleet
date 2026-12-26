package fr.twidev.dynamix.cluster;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.command.CommandFailedException;
import fr.twidev.dynamix.command.CommandResult;
import fr.twidev.dynamix.command.CommandRunner;
import fr.twidev.dynamix.command.linux.Conntrack;
import fr.twidev.dynamix.command.linux.Ip;
import fr.twidev.dynamix.command.linux.Iptables;
import fr.twidev.dynamix.command.linux.Iptables.Redirect;
import fr.twidev.dynamix.config.MasterSettings;
import fr.twidev.dynamix.network.GreTunnel;
import fr.twidev.dynamix.node.Node;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Manages the master side of the tunnels.
 *
 * <p>Each node has its own interface. What it sends to its gateway is redirected to the shared
 * services, so a node reaches Redis or SQL without knowing where they really run.
 */
public final class TunnelManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(TunnelManager.class);
    private static final String DEVICE_PREFIX = "gre";
    private static final Duration TRACKING_TIMEOUT = Duration.ofMinutes(10);

    private final CommandRunner runner;
    private final MasterSettings master;

    /**
     * Creates a manager for the tunnels of this master.
     *
     * @param runner runs the commands on the master
     * @param master addresses of the master
     */
    public TunnelManager(CommandRunner runner, MasterSettings master) {
        this.runner = runner;
        this.master = master;
    }

    /**
     * Opens the tunnel to a node, replacing any leftover of a previous node with the same id.
     *
     * @param node node at the other end
     * @throws CommandFailedException if the tunnel cannot be set up
     */
    public void open(Node node) {
        close(node);

        GreTunnel tunnel = tunnelTo(node);
        Ip.openTunnel(tunnel).forEach(runner::runOrThrow);
        runner.runOrThrow(Iptables.add(redirectFrom(node)));

        // The master may sit behind NAT: tracking the flow up front lets the first packets of the node in.
        tryRun(Conntrack.forget(tunnel));
        runner.runOrThrow(Conntrack.track(tunnel, TRACKING_TIMEOUT));
        LOGGER.info("Tunnel {} to {} is up", tunnel.device(), node.name());
    }

    /**
     * Removes the tunnel to a node and its redirection. Skips the parts that do not exist.
     *
     * @param node node at the other end
     */
    public void close(Node node) {
        tryRun(Iptables.remove(redirectFrom(node)));
        tryRun(Ip.deleteLink(deviceOf(node)));
    }

    private GreTunnel tunnelTo(Node node) {
        return new GreTunnel(deviceOf(node), master.tunnelIp(), node.publicIp(),
                node.link().gateway(), node.link().subnet());
    }

    private Redirect redirectFrom(Node node) {
        return new Redirect(deviceOf(node), node.link().gateway(), master.serviceIp());
    }

    private void tryRun(Command command) {
        try {
            CommandResult result = runner.run(command);
            if (!result.isSuccess()) {
                LOGGER.debug("Nothing to clean up: {}", result.output());
            }
        } catch (CommandFailedException e) {
            LOGGER.warn("Clean-up failed: {}", e.getMessage());
        }
    }

    private static String deviceOf(Node node) {
        return DEVICE_PREFIX + node.id();
    }
}
