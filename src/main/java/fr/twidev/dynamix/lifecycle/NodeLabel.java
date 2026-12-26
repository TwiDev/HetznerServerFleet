package fr.twidev.dynamix.lifecycle;

import java.util.Map;
import java.util.Optional;

/**
 * Labels that make a server a node.
 */
enum NodeLabel {

    /** Tells the servers of Dynamix from the others. */
    MANAGED("dynamix"),
    /** Name of the template the node was created from. */
    TEMPLATE("type"),
    /** Number of the node. */
    NODE_ID("uniqueId");

    private final String key;

    NodeLabel(String key) {
        this.key = key;
    }

    /**
     * Returns the key of the label at the provider.
     *
     * @return the key
     */
    String key() {
        return key;
    }

    /**
     * Reads the label among those of a server.
     *
     * @param labels labels of the server
     * @return the value, or nothing if the server does not have the label
     */
    Optional<String> in(Map<String, String> labels) {
        return Optional.ofNullable(labels.get(key));
    }
}
