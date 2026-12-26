package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.common.MemorySize;
import fr.twidev.dynamix.common.Secret;
import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.node.NodeId;
import fr.twidev.dynamix.node.NodeLink;

/**
 * Everything a step can know about the node it sets up.
 *
 * @param id             number of the node
 * @param template       template it is created from
 * @param link           private link to the master
 * @param memory         memory CloudNet may give to the Minecraft servers
 * @param image          system of the server
 * @param masterPublicIp public address of the master, the other end of the tunnel
 * @param serviceIp      internal address of the shared services, that the stored files refer to
 * @param sshSource      addresses allowed to log in
 * @param redisPassword  password of the shared Redis
 */
public record ProvisioningContext(
        NodeId id,
        NodeTemplate template,
        NodeLink link,
        MemorySize memory,
        ServerImage image,
        Ipv4Address masterPublicIp,
        Ipv4Address serviceIp,
        Ipv4Subnet sshSource,
        Secret redisPassword) {
}
