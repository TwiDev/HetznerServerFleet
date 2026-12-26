package fr.twidev.dynamix.node;

import fr.twidev.dynamix.network.Ipv4Address;

/**
 * A node of the cluster.
 *
 * @param id         number of the node
 * @param template   name of the template it was created from
 * @param serverId   id of its server at the cloud provider
 * @param serverName name of its server at the cloud provider
 * @param publicIp   public address of the server
 * @param link       private link to the master
 */
public record Node(
        NodeId id, String template, long serverId, String serverName, Ipv4Address publicIp, NodeLink link) {

    /**
     * Name of the node in the CloudNet cluster.
     *
     * @return a name such as {@code Node-2}
     */
    public String name() {
        return id.nodeName();
    }
}
