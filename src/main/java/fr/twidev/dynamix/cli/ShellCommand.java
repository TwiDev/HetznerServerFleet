package fr.twidev.dynamix.cli;

import java.io.PrintStream;
import java.util.List;

/**
 * A command of the operator shell.
 */
public interface ShellCommand {

    /**
     * Word typed to run the command.
     *
     * @return a single word, in lower case
     */
    String name();

    /**
     * Arguments, as shown in the help. Empty if there are none.
     *
     * @return the arguments, required ones between angle brackets and optional ones between square brackets
     */
    String usage();

    /**
     * Tells what the command does, for the help.
     *
     * @return a few words
     */
    String description();

    /**
     * Runs the command.
     *
     * @param arguments words typed after the name
     * @param out       where to print the result
     * @throws UsageException if the arguments are wrong
     */
    void execute(List<String> arguments, PrintStream out);
}
