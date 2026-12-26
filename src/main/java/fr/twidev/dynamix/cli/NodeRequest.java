package fr.twidev.dynamix.cli;

import java.util.List;
import java.util.Locale;

/**
 * Arguments shared by the commands about a node to come.
 *
 * @param template    name of the template
 * @param machineType name of the server type
 */
record NodeRequest(String template, String machineType) {

    /** Usage of the commands taking these arguments. */
    static final String USAGE = "<template> <server type>";

    /**
     * Reads the arguments, ignoring their case.
     *
     * @param arguments words typed after the name of the command
     * @return the request
     * @throws UsageException if there are not exactly two arguments
     */
    static NodeRequest parse(List<String> arguments) {
        if (arguments.size() != 2) {
            throw new UsageException();
        }
        return new NodeRequest(
                arguments.get(0).toLowerCase(Locale.ROOT), arguments.get(1).toLowerCase(Locale.ROOT));
    }
}
