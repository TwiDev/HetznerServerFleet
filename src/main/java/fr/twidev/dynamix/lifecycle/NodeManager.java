package fr.twidev.dynamix.lifecycle;

import fr.twidev.dynamix.cloud.CloudProvider;
import fr.twidev.dynamix.cloud.CloudServer;
import fr.twidev.dynamix.cloud.CloudServerSpec;
import fr.twidev.dynamix.cloud.MachineType;
import fr.twidev.dynamix.cloudinit.CloudInit;
import fr.twidev.dynamix.cluster.ClusterMembership;
import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.common.MemorySize;
import fr.twidev.dynamix.common.Secret;
import fr.twidev.dynamix.config.DynamixConfig;
import fr.twidev.dynamix.node.Node;
import fr.twidev.dynamix.node.NodeId;
import fr.twidev.dynamix.node.NodeNetwork;
import fr.twidev.dynamix.provisioning.NodeTemplate;
import fr.twidev.dynamix.provisioning.Provisioner;
import fr.twidev.dynamix.provisioning.ProvisioningContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Creates, lists and deletes nodes.
 *
 * <p>Methods that change something are synchronized, as the shell and the {@link NodeWatcher} run on
 * different threads and would otherwise fight over node ids and tunnels.
 */
public class NodeManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(NodeManager.class);

    /** Memory left to the operating system, Redis and CloudNet itself. */
    private static final MemorySize RESERVED_MEMORY = MemorySize.ofGigabytes(1);
    private static final MemorySize NO_MEMORY = MemorySize.ofMegabytes(0);

    private final DynamixConfig config;
    private final CloudProvider cloud;
    private final NodeNetwork network;
    private final NodeRegistry registry;
    private final ClusterMembership cluster;

    /** Nodes seen by the last call to {@link #cleanUpVanishedNodes()}. */
    private List<Node> lastSeen = List.of();

    /**
     * Creates a manager.
     *
     * @param config  configuration, with the templates
     * @param cloud   where the servers are
     * @param cluster connects the nodes to the master
     */
    public NodeManager(DynamixConfig config, CloudProvider cloud, ClusterMembership cluster) {
        this.config = config;
        this.cloud = cloud;
        this.cluster = cluster;
        this.network = new NodeNetwork(config.network(), config.master().serviceIp());
        this.registry = new NodeRegistry(cloud, network);
    }

    /**
     * Lists the nodes, ordered by id.
     *
     * @return the nodes, whatever their template
     */
    public List<Node> list() {
        return registry.list();
    }

    /**
     * Shows the script the next node would run on its first boot, with its secrets masked. Nothing is
     * created.
     *
     * @param templateName    name of the template
     * @param machineTypeName name of the server type
     * @return the script, with {@link Secret#MASKED} in place of the password
     * @throws DynamixException if the template or the server type does not exist
     */
    public CloudInit preview(String templateName, String machineTypeName) {
        return scriptFor(registry.nextFreeId(), findTemplate(templateName), findMachineType(machineTypeName),
                Secret.MASKED);
    }

    /**
     * Creates a server and joins it to the cluster.
     *
     * <p>Everything that can be checked is checked before anything is changed. If the node cannot join
     * once its server exists, the server is deleted so that it is not billed for nothing.
     *
     * @param templateName    name of the template
     * @param machineTypeName name of the server type
     * @return the node, whose first boot may still be running
     * @throws DynamixException if the node cannot be created
     */
    public synchronized Node create(String templateName, String machineTypeName) {
        NodeTemplate template = findTemplate(templateName);
        MachineType machineType = findMachineType(machineTypeName);
        long sshKeyId = cloud.findSshKeyId(template.sshKeyName())
                .orElseThrow(() -> new DynamixException("Unknown SSH key '" + template.sshKeyName() + "'"));
        NodeId id = registry.nextFreeId();
        CloudInit script = scriptFor(id, template, machineType, config.redisPassword());

        LOGGER.info("Creating {} from template {} on a {}", id.nodeName(), template.name(), machineType.name());
        cloud.detachVolume(template.volumeId());
        return join(cloud.createServer(new CloudServerSpec(
                serverNameFor(template),
                machineType.name(),
                config.hetzner().location(),
                config.hetzner().image().imageName(),
                sshKeyId,
                template.volumeId(),
                new Secret(script.render()),
                registry.labelsFor(id, template.name()))));
    }

    /**
     * Removes a node from the cluster and deletes its server.
     *
     * @param id id of the node
     * @throws DynamixException if there is no such node, or if its server cannot be deleted
     */
    public synchronized void delete(NodeId id) {
        Node node = list().stream()
                .filter(candidate -> candidate.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new DynamixException("There is no node " + id));

        LOGGER.info("Deleting {} ({})", node.name(), node.serverName());
        cluster.leave(node);
        cloud.deleteServer(node.serverId());
        lastSeen = lastSeen.stream().filter(seen -> seen.serverId() != node.serverId()).toList();
    }

    /**
     * Cleans up after the nodes whose server was deleted without Dynamix, from the Hetzner console
     * for instance, since the previous call.
     *
     * @throws DynamixException if the provider cannot be reached, in which case nothing is cleaned up
     */
    public synchronized void cleanUpVanishedNodes() {
        List<Node> current = list();
        Set<Long> serverIds = current.stream().map(Node::serverId).collect(Collectors.toSet());
        Set<NodeId> usedIds = current.stream().map(Node::id).collect(Collectors.toSet());

        for (Node node : lastSeen) {
            // If the id already belongs to a new server, its tunnel and cluster entry are the new ones.
            if (!serverIds.contains(node.serverId()) && !usedIds.contains(node.id())) {
                LOGGER.warn("The server of {} is gone, cleaning up", node.name());
                cluster.leave(node);
            }
        }
        lastSeen = current;
    }

    private Node join(CloudServer server) {
        try {
            Node node = registry.read(server);
            cluster.join(node);
            return node;
        } catch (RuntimeException e) {
            LOGGER.error("Server {} cannot join the cluster, deleting it", server.name());
            try {
                cloud.deleteServer(server.id());
            } catch (RuntimeException deletionFailure) {
                LOGGER.error("Server {} could not be deleted either, delete it by hand", server.name());
                e.addSuppressed(deletionFailure);
            }
            throw e;
        }
    }

    private CloudInit scriptFor(NodeId id, NodeTemplate template, MachineType machineType, Secret redisPassword) {
        MemorySize memory = machineType.memory().minus(RESERVED_MEMORY);
        if (memory.compareTo(NO_MEMORY) <= 0) {
            throw new DynamixException("Server type '" + machineType.name() + "' does not have enough memory");
        }
        return Provisioner.scriptFor(new ProvisioningContext(
                id,
                template,
                network.linkOf(id),
                memory,
                config.hetzner().image(),
                config.master().publicIp(),
                config.master().serviceIp(),
                config.sshSource(),
                redisPassword));
    }

    private NodeTemplate findTemplate(String name) {
        return Optional.ofNullable(config.templates().get(name))
                .orElseThrow(() -> new DynamixException(
                        "Unknown template '%s', available: %s".formatted(name, config.templates().keySet())));
    }

    private MachineType findMachineType(String name) {
        return cloud.findMachineType(name)
                .orElseThrow(() -> new DynamixException("Unknown server type '" + name + "'"));
    }

    /** A server name is a host name, limited to 63 characters: the dashes of the UUID do not fit. */
    private static String serverNameFor(NodeTemplate template) {
        return template.name() + "-" + UUID.randomUUID().toString().replace("-", "");
    }
}
