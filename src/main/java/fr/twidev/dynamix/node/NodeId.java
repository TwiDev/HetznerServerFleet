package fr.twidev.dynamix.node;

import fr.twidev.dynamix.common.DynamixException;

/**
 * Number of a node in the cluster. Its name, its subnet and its tunnel all derive from it.
 *
 * @param value number of the node, between {@value #FIRST} and {@value #LAST}
 */
public record NodeId(int value) implements Comparable<NodeId> {

    /** The CloudNet master is node 1. */
    public static final int FIRST = 2;
    /** The number of a node is also a byte of its addresses. */
    public static final int LAST = 254;

    private static final String NAME_PREFIX = "Node-";

    /**
     * Checks that the number can be given to a node.
     *
     * @param value number of the node, between {@value #FIRST} and {@value #LAST}
     * @throws DynamixException if the number is not between {@value #FIRST} and {@value #LAST}
     */
    public NodeId {
        if (value < FIRST || value > LAST) {
            throw new DynamixException("A node id is between " + FIRST + " and " + LAST);
        }
    }

    /**
     * Reads the number of a node.
     *
     * @param text number typed by the operator, or read from a label
     * @return the id
     * @throws DynamixException if the text is not the number of a node
     */
    public static NodeId parse(String text) {
        try {
            return new NodeId(Integer.parseInt(text));
        } catch (NumberFormatException e) {
            throw new DynamixException("'" + text + "' is not a node id", e);
        }
    }

    /**
     * Name of the node in the CloudNet cluster.
     *
     * @return a name such as {@code Node-2}
     */
    public String nodeName() {
        return NAME_PREFIX + value;
    }

    @Override
    public int compareTo(NodeId other) {
        return Integer.compare(value, other.value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
