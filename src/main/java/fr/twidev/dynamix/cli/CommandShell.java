package fr.twidev.dynamix.cli;

import fr.twidev.dynamix.common.DynamixException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Interactive prompt that reads commands until {@code exit} or the end of the input.
 */
public final class CommandShell {

    private static final Logger LOGGER = LoggerFactory.getLogger(CommandShell.class);
    private static final String HELP = "help";
    private static final String EXIT = "exit";
    private static final String PROMPT = "> ";
    private static final String HELP_LINE = "  %-34s %s%n";

    private final BufferedReader in;
    private final PrintStream out;
    private final Map<String, ShellCommand> commands = new LinkedHashMap<>();

    /**
     * Creates a shell.
     *
     * @param in       what the operator types
     * @param out      where the prompt and the results are printed
     * @param commands commands of the shell, in the order the help shows them
     */
    public CommandShell(BufferedReader in, PrintStream out, Collection<ShellCommand> commands) {
        this.in = in;
        this.out = out;
        commands.forEach(command -> this.commands.put(command.name(), command));
    }

    /**
     * Reads and runs commands until {@code exit} or the end of the input. A command that fails is reported, and
     * the shell goes on.
     *
     * @throws IOException if the input cannot be read
     */
    public void run() throws IOException {
        out.println("Type 'help' to list the commands.");
        while (true) {
            out.print(PROMPT);
            out.flush();
            String line = in.readLine();
            if (line == null) {
                return;
            }
            if (line.isBlank()) {
                continue;
            }

            List<String> words = List.of(line.strip().split("\\s+"));
            String name = words.get(0).toLowerCase(Locale.ROOT);
            if (name.equals(EXIT)) {
                return;
            }
            if (name.equals(HELP)) {
                printHelp();
            } else {
                execute(name, words.subList(1, words.size()));
            }
        }
    }

    private void execute(String name, List<String> arguments) {
        ShellCommand command = commands.get(name);
        if (command == null) {
            out.printf("Unknown command '%s', type 'help' to list the commands.%n", name);
            return;
        }
        try {
            command.execute(arguments, out);
        } catch (UsageException e) {
            out.println("Usage: " + synopsis(command));
        } catch (DynamixException e) {
            out.println("Error: " + e.getMessage());
            LOGGER.debug("Command '{}' failed", name, e);
        } catch (RuntimeException e) {
            out.println("Unexpected error, see the log for details: " + e.getMessage());
            LOGGER.error("Command '{}' failed", name, e);
        }
    }

    private void printHelp() {
        commands.values().forEach(command -> printHelpLine(synopsis(command), command.description()));
        printHelpLine(HELP, "Show this help");
        printHelpLine(EXIT, "Quit Dynamix, the nodes keep running");
    }

    private void printHelpLine(String synopsis, String description) {
        out.printf(HELP_LINE, synopsis, description);
    }

    private static String synopsis(ShellCommand command) {
        return (command.name() + " " + command.usage()).strip();
    }
}
