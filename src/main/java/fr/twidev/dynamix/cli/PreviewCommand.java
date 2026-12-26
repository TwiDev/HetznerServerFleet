package fr.twidev.dynamix.cli;

import fr.twidev.dynamix.lifecycle.NodeManager;

import java.io.PrintStream;
import java.util.List;

/** Shows the first boot script of a node, without creating it. */
public final class PreviewCommand implements ShellCommand {

    private final NodeManager nodes;

    /**
     * Creates the command.
     *
     * @param nodes manager that prepares the script
     */
    public PreviewCommand(NodeManager nodes) {
        this.nodes = nodes;
    }

    @Override
    public String name() {
        return "preview";
    }

    @Override
    public String usage() {
        return NodeRequest.USAGE;
    }

    @Override
    public String description() {
        return "Show what a node would run on its first boot";
    }

    @Override
    public void execute(List<String> arguments, PrintStream out) {
        NodeRequest request = NodeRequest.parse(arguments);
        out.print(nodes.preview(request.template(), request.machineType()).render());
    }
}
