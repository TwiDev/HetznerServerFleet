package fr.twidev.dynamix.cli;

import fr.twidev.dynamix.lifecycle.NodeManager;
import fr.twidev.dynamix.node.Node;

import java.io.PrintStream;
import java.util.List;

/** Lists the nodes, optionally of a single template. */
public final class ListCommand implements ShellCommand {

    private final NodeManager nodes;

    /**
     * Creates the command.
     *
     * @param nodes manager that lists the nodes
     */
    public ListCommand(NodeManager nodes) {
        this.nodes = nodes;
    }

    @Override
    public String name() {
        return "list";
    }

    @Override
    public String usage() {
        return "[template]";
    }

    @Override
    public String description() {
        return "List the nodes";
    }

    @Override
    public void execute(List<String> arguments, PrintStream out) {
        if (arguments.size() > 1) {
            throw new UsageException();
        }
        List<Node> matching = nodes.list().stream()
                .filter(node -> arguments.isEmpty() || node.template().equalsIgnoreCase(arguments.get(0)))
                .toList();
        if (matching.isEmpty()) {
            out.println("No node is running");
            return;
        }
        Table table = new Table("NODE", "TEMPLATE", "PUBLIC IP", "TUNNEL IP", "SERVER");
        matching.forEach(node -> table.add(
                node.name(), node.template(), node.publicIp(), node.link().node(), node.serverName()));
        table.print(out);
    }
}
