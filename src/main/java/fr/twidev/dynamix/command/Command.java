package fr.twidev.dynamix.command;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * A system command, as a program and its arguments.
 *
 * <p>The arguments always stay separate. Whether the command runs here or on the first boot of a
 * node, no value can be mistaken for shell syntax.
 *
 * @param words the program, then its arguments
 */
public record Command(List<String> words) {

    /**
     * Checks that there is a program to run, and copies the words.
     *
     * @param words the program, then its arguments
     * @throws IllegalArgumentException if there is no word
     */
    public Command {
        if (words.isEmpty()) {
            throw new IllegalArgumentException("A command needs a program");
        }
        words = List.copyOf(words);
    }

    /**
     * Creates a command. Arguments are converted to text.
     *
     * @param program   name or path of the program
     * @param arguments arguments of any type, given to the program as text
     * @return the command
     */
    public static Command of(String program, Object... arguments) {
        return new Command(List.of(program)).with(arguments);
    }

    /**
     * Returns this command followed by more arguments.
     *
     * @param arguments arguments of any type, given to the program as text
     * @return a longer command, this one being unchanged
     */
    public Command with(Object... arguments) {
        return new Command(concat(words, Arrays.stream(arguments).map(String::valueOf).toList()));
    }

    /**
     * Returns this command followed by the words of another one, which it is meant to start.
     *
     * @param other command to start
     * @return a longer command, this one being unchanged
     */
    public Command running(Command other) {
        return new Command(concat(words, other.words));
    }

    /**
     * Returns the program the command starts.
     *
     * @return the first word
     */
    public String program() {
        return words.get(0);
    }

    /** Readable form, for logs and error messages only. */
    @Override
    public String toString() {
        return String.join(" ", words).strip();
    }

    private static List<String> concat(List<String> first, List<String> second) {
        return Stream.concat(first.stream(), second.stream()).toList();
    }
}
