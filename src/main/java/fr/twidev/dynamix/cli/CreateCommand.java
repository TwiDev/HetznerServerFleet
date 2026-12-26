package fr.twidev.dynamix.cli;

import fr.twidev.dynamix.lifecycle.NodeManager;
import fr.twidev.dynamix.node.Node;

import java.io.PrintStream;
import java.util.List;

/** Creates a node from a template. */
public final class CreateCommand implements ShellCommand {

    private final NodeManager nodes;

    /**
     * Creates the command.
     *
     * @param nodes manager that creates the node
     */
    public CreateCommand(NodeManager nodes) {
        this.nodes = nodes;
    }

    @Override
    public String name() {
        return "create";
    }

    @Override
    public String usage() {
        return NodeRequest.USAGE;
    }

    @Override
    public String description() {
        return "Create a node";
    }

    @Override
    public void execute(List<String> arguments, PrintStream out) {
        NodeRequest request = NodeRequest.parse(arguments);
        Node node = nodes.create(request.template(), request.machineType());
        out.printf("%s created: %s, tunnel %s%n", node.name(), node.publicIp(), node.link().node());
    }
}
