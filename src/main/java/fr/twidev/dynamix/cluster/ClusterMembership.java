package fr.twidev.dynamix.cluster;

import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.node.Node;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * What it takes for the master to know a node: a tunnel, and an entry in the CloudNet cluster.
 */
public final class ClusterMembership {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClusterMembership.class);

    private final TunnelManager tunnels;
    private final CloudNetConsole console;

    /**
     * Groups the two parts of a membership.
     *
     * @param tunnels opens and closes the tunnels
     * @param console adds and removes the nodes in CloudNet
     */
    public ClusterMembership(TunnelManager tunnels, CloudNetConsole console) {
        this.tunnels = tunnels;
        this.console = console;
    }

    /**
     * Connects a node. If it fails halfway, what was done is undone.
     *
     * @param node node to connect
     * @throws DynamixException if the node cannot be connected
     */
    public void join(Node node) {
        try {
            tunnels.open(node);
            console.register(node);
        } catch (RuntimeException e) {
            leave(node);
            throw e;
        }
    }

    /**
     * Disconnects a node, as far as possible: a silent console must not keep a server alive.
     *
     * @param node node to disconnect, even if it is only partly connected
     */
    public void leave(Node node) {
        try {
            console.unregister(node);
        } catch (DynamixException e) {
            LOGGER.warn("Cannot remove {} from the CloudNet cluster: {}", node.name(), e.getMessage());
        }
        tunnels.close(node);
    }
}
