package fr.twidev.dynamix.node;

import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.network.Ipv4Subnet;

/**
 * Private link between the master and one node.
 *
 * @param subnet subnet holding both ends and nothing else
 */
public record NodeLink(Ipv4Subnet subnet) {

    private static final int GATEWAY = 1;
    private static final int NODE = 2;

    /**
     * Address of the master on this link.
     *
     * @return the first usable address of the subnet
     */
    public Ipv4Address gateway() {
        return subnet.host(GATEWAY);
    }

    /**
     * Address of the node on this link.
     *
     * @return the second usable address of the subnet
     */
    public Ipv4Address node() {
        return subnet.host(NODE);
    }
}
