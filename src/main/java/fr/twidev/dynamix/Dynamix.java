package fr.twidev.dynamix;

import fr.twidev.dynamix.cloud.CloudProvider;
import fr.twidev.dynamix.cloud.hetzner.HetznerCloudProvider;
import fr.twidev.dynamix.cluster.CloudNetConsole;
import fr.twidev.dynamix.cluster.ClusterMembership;
import fr.twidev.dynamix.cluster.TunnelManager;
import fr.twidev.dynamix.command.CommandRunner;
import fr.twidev.dynamix.command.ProcessCommandRunner;
import fr.twidev.dynamix.config.DynamixConfig;
import fr.twidev.dynamix.lifecycle.NodeManager;
import fr.twidev.dynamix.lifecycle.NodeWatcher;
import me.tomsdevsn.hetznercloud.HetznerCloudAPI;

/**
 * Dynamix as a library: everything the shell does is available from here.
 *
 * <pre>{@code
 * try (Dynamix dynamix = Dynamix.start(config)) {
 *     Node node = dynamix.nodes().create("basic", "cpx31");
 *     dynamix.nodes().delete(node.id());
 * }
 * }</pre>
 */
public final class Dynamix implements AutoCloseable {

    private final CloudProvider cloud;
    private final NodeManager nodes;
    private final NodeWatcher watcher;

    private Dynamix(DynamixConfig config, CloudProvider cloud, CommandRunner runner) {
        this.cloud = cloud;
        this.nodes = new NodeManager(config, cloud, new ClusterMembership(
                new TunnelManager(runner, config.master()),
                new CloudNetConsole(runner, config.cloudNet())));
        this.watcher = new NodeWatcher(nodes, config.watchInterval());
    }

    /**
     * Connects to Hetzner and starts watching the nodes.
     *
     * @param config configuration
     * @return a running instance, to close once done
     */
    public static Dynamix start(DynamixConfig config) {
        HetznerCloudAPI api = new HetznerCloudAPI(config.hetznerToken().reveal());
        return start(config, new HetznerCloudProvider(api), new ProcessCommandRunner());
    }

    /**
     * Same as {@link #start(DynamixConfig)}, with another cloud or another way to run commands.
     *
     * @param config configuration
     * @param cloud  where the servers are created
     * @param runner runs the commands on the master
     * @return a running instance, to close once done
     */
    public static Dynamix start(DynamixConfig config, CloudProvider cloud, CommandRunner runner) {
        Dynamix dynamix = new Dynamix(config, cloud, runner);
        dynamix.watcher.start();
        return dynamix;
    }

    /**
     * Gives access to the nodes: create, preview, list and delete.
     *
     * @return the manager of the nodes
     */
    public NodeManager nodes() {
        return nodes;
    }

    /**
     * Gives access to the cloud provider, to list the server types for instance.
     *
     * @return the provider the nodes are created at
     */
    public CloudProvider cloud() {
        return cloud;
    }

    /** Stops watching. The nodes keep running. */
    @Override
    public void close() {
        watcher.close();
    }
}
