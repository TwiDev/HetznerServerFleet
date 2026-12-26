package fr.twidev.dynamix.cli;

import fr.twidev.dynamix.cloud.CloudProvider;

import java.io.PrintStream;
import java.util.List;

/** Lists the server types a node can run on. */
public final class MachineTypesCommand implements ShellCommand {

    private final CloudProvider cloud;

    /**
     * Creates the command.
     *
     * @param cloud provider that lists the server types
     */
    public MachineTypesCommand(CloudProvider cloud) {
        this.cloud = cloud;
    }

    @Override
    public String name() {
        return "types";
    }

    @Override
    public String usage() {
        return "";
    }

    @Override
    public String description() {
        return "List the Hetzner server types";
    }

    @Override
    public void execute(List<String> arguments, PrintStream out) {
        if (!arguments.isEmpty()) {
            throw new UsageException();
        }
        Table table = new Table("TYPE", "CPU", "CORES", "MEMORY", "DISK");
        cloud.listMachineTypes().forEach(type -> table.add(
                type.name(), type.cpuType(), type.cores(), type.memory(), type.disk()));
        table.print(out);
    }
}
