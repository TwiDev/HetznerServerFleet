package fr.twidev.dynamix.node;

import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.network.Ipv4Subnet;

import java.util.Set;
import java.util.stream.IntStream;

/**
 * Address plan of the private network. It is divided in blocks, and node {@code n} owns the nth one.
 */
public final class NodeNetwork {

    /** Size of the whole network: one block per possible node id. */
    public static final int NETWORK_PREFIX_LENGTH = 16;

    private static final int BLOCK_PREFIX_LENGTH = 24;
    /** The smallest subnet with room for two machines. */
    private static final int LINK_PREFIX_LENGTH = 30;

    private final Ipv4Subnet network;
    private final Ipv4Address services;

    /**
     * Creates an address plan.
     *
     * @param network  range of the private network
     * @param services address of the shared services, whose block is never given to a node
     * @throws DynamixException if the network is not a /{@value #NETWORK_PREFIX_LENGTH}
     */
    public NodeNetwork(Ipv4Subnet network, Ipv4Address services) {
        if (network.prefixLength() != NETWORK_PREFIX_LENGTH) {
            throw new DynamixException("The private network must be a /" + NETWORK_PREFIX_LENGTH + ", not " + network);
        }
        this.network = network;
        this.services = services;
    }

    /**
     * Returns the private link of a node. It only depends on the id, and is the same every time.
     *
     * @param id id of the node
     * @return the link between this node and the master
     */
    public NodeLink linkOf(NodeId id) {
        return new NodeLink(blockOf(id).divide(0, LINK_PREFIX_LENGTH));
    }

    /**
     * Finds the smallest id that is not used yet.
     *
     * @param used ids of the existing nodes
     * @return an id that no node uses
     * @throws DynamixException if every id is taken
     */
    public NodeId nextFreeId(Set<NodeId> used) {
        return IntStream.rangeClosed(NodeId.FIRST, NodeId.LAST)
                .mapToObj(NodeId::new)
                .filter(id -> !used.contains(id))
                .filter(id -> !blockOf(id).contains(services))
                .findFirst()
                .orElseThrow(() -> new DynamixException("No node id available in " + network));
    }

    private Ipv4Subnet blockOf(NodeId id) {
        return network.divide(id.value(), BLOCK_PREFIX_LENGTH);
    }
}
