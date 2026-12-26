package fr.twidev.dynamix.cluster;

import fr.twidev.dynamix.cloudnet.CloudNetCommands;
import fr.twidev.dynamix.command.CommandRunner;
import fr.twidev.dynamix.command.linux.Screen;
import fr.twidev.dynamix.config.CloudNetSettings;
import fr.twidev.dynamix.node.Node;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Adds and removes nodes in the CloudNet cluster by typing into the console of the master, which
 * runs inside a {@code screen} session.
 */
public final class CloudNetConsole {

    private static final Logger LOGGER = LoggerFactory.getLogger(CloudNetConsole.class);

    private final CommandRunner runner;
    private final CloudNetSettings settings;

    /**
     * Creates a console.
     *
     * @param runner   runs the commands on the master
     * @param settings where the console of the master is
     */
    public CloudNetConsole(CommandRunner runner, CloudNetSettings settings) {
        this.runner = runner;
        this.settings = settings;
    }

    /**
     * Declares a node to the cluster, replacing any previous declaration with the same name.
     *
     * @param node node to declare
     * @throws fr.twidev.dynamix.command.CommandFailedException if the console does not answer
     */
    public void register(Node node) {
        unregister(node);
        type(CloudNetCommands.addNode(node.name(), node.link().node(), settings.nodePort()));
        LOGGER.info("{} added to the CloudNet cluster", node.name());
    }

    /**
     * Removes a node from the cluster.
     *
     * @param node node to remove
     * @throws fr.twidev.dynamix.command.CommandFailedException if the console does not answer
     */
    public void unregister(Node node) {
        type(CloudNetCommands.removeNode(node.name()));
    }

    private void type(String line) {
        runner.runOrThrow(Screen.type(settings.screenSession(), line));
    }
}
