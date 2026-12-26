package fr.twidev.dynamix.cli;

import fr.twidev.dynamix.lifecycle.NodeManager;
import fr.twidev.dynamix.node.NodeId;

import java.io.PrintStream;
import java.util.List;

/** Deletes a node and its server. */
public final class DeleteCommand implements ShellCommand {

    private final NodeManager nodes;

    /**
     * Creates the command.
     *
     * @param nodes manager that deletes the node
     */
    public DeleteCommand(NodeManager nodes) {
        this.nodes = nodes;
    }

    @Override
    public String name() {
        return "delete";
    }

    @Override
    public String usage() {
        return "<node id>";
    }

    @Override
    public String description() {
        return "Delete a node and its server";
    }

    @Override
    public void execute(List<String> arguments, PrintStream out) {
        if (arguments.size() != 1) {
            throw new UsageException();
        }
        NodeId id = NodeId.parse(arguments.get(0));
        nodes.delete(id);
        out.println(id.nodeName() + " deleted");
    }
}
