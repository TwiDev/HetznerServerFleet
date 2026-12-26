package fr.twidev.dynamix.cloudnet;

import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.network.Port;

/**
 * Lines understood by the console of CloudNet, on the master as well as on the nodes.
 */
public final class CloudNetCommands {

    private CloudNetCommands() {
    }

    /**
     * Declares a node to the cluster.
     *
     * @param node    name of the node
     * @param address address the master reaches the node at
     * @param port    port the node listens on
     * @return the line to type
     */
    public static String addNode(String node, Ipv4Address address, Port port) {
        return "cluster add %s %s:%s".formatted(node, address, port);
    }

    /**
     * Removes a node from the cluster.
     *
     * @param node name of the node
     * @return the line to type
     */
    public static String removeNode(String node) {
        return "cluster remove " + node;
    }

    /**
     * Creates services from a task on a node, and starts them.
     *
     * @param task  name of the task describing the services
     * @param count number of services
     * @param node  name of the node that runs them
     * @return the line to type
     */
    public static String startServices(String task, int count, String node) {
        return "create by %s %d node=%s --start".formatted(task, count, node);
    }
}
