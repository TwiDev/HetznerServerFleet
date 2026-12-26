package fr.twidev.dynamix.lifecycle;

import fr.twidev.dynamix.cloud.CloudProvider;
import fr.twidev.dynamix.cloud.CloudServer;
import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.node.Node;
import fr.twidev.dynamix.node.NodeId;
import fr.twidev.dynamix.node.NodeNetwork;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Finds the nodes among the servers of the cloud provider.
 *
 * <p>The provider is the source of truth: a node is a server carrying the right labels, so nothing
 * has to be stored locally and a restart loses no information.
 */
final class NodeRegistry {

    private static final Logger LOGGER = LoggerFactory.getLogger(NodeRegistry.class);
    private static final String MANAGED = "true";

    private final CloudProvider cloud;
    private final NodeNetwork network;

    /**
     * Creates a registry.
     *
     * @param cloud   where the servers are
     * @param network address plan the links are computed from
     */
    NodeRegistry(CloudProvider cloud, NodeNetwork network) {
        this.cloud = cloud;
        this.network = network;
    }

    /**
     * Lists the nodes, ordered by id.
     *
     * @return the valid nodes, the others being logged and left out
     */
    List<Node> list() {
        return cloud.listServers(NodeLabel.MANAGED.key()).stream()
                .flatMap(this::readIfValid)
                .sorted(Comparator.comparing(Node::id))
                .toList();
    }

    /**
     * Finds an id for a new node.
     *
     * @return the smallest id that no server uses
     */
    NodeId nextFreeId() {
        return network.nextFreeId(list().stream().map(Node::id).collect(Collectors.toSet()));
    }

    /**
     * Labels to put on a server for it to become a node.
     *
     * @param id       id of the node to come
     * @param template name of its template
     * @return the labels
     */
    Map<String, String> labelsFor(NodeId id, String template) {
        return Map.of(
                NodeLabel.MANAGED.key(), MANAGED,
                NodeLabel.TEMPLATE.key(), template,
                NodeLabel.NODE_ID.key(), id.toString());
    }

    /**
     * Reads the node a server stands for.
     *
     * @param server server to read
     * @return the node
     * @throws DynamixException if its labels or its address are missing or invalid
     */
    Node read(CloudServer server) {
        NodeId id = NodeLabel.NODE_ID.in(server.labels()).map(NodeId::parse)
                .orElseThrow(() -> new DynamixException("no node id"));
        return new Node(
                id,
                NodeLabel.TEMPLATE.in(server.labels()).orElseThrow(() -> new DynamixException("no template")),
                server.id(),
                server.name(),
                server.publicIp().orElseThrow(() -> new DynamixException("no public IPv4 address")),
                network.linkOf(id));
    }

    private Stream<Node> readIfValid(CloudServer server) {
        try {
            return Stream.of(read(server));
        } catch (DynamixException e) {
            LOGGER.warn("Server {} is not a valid node: {}", server.name(), e.getMessage());
            return Stream.empty();
        }
    }
}
