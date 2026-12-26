package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.RemotePath;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Changes inside existing files, with {@code sed}. */
public final class Sed {

    private static final String PROGRAM = "sed";
    private static final String IN_PLACE = "--in-place";

    private Sed() {
    }

    /**
     * Replaces every occurrence of some texts, taken literally, in several files.
     *
     * @param replacements new texts, by the text they replace
     * @param files        files to change, which must exist
     * @return the command
     */
    public static Command replace(Map<String, String> replacements, List<RemotePath> files) {
        String script = replacements.entrySet().stream()
                .map(entry -> "s/%s/%s/g".formatted(escapePattern(entry.getKey()), escapeValue(entry.getValue())))
                .collect(Collectors.joining("; "));
        return Command.of(PROGRAM, IN_PLACE, script).with(files.toArray());
    }

    /**
     * Adds a line at the end of a file.
     *
     * @param line line to add, without a line break
     * @param file file to change, which must not be empty
     * @return the command
     */
    public static Command append(String line, RemotePath file) {
        return Command.of(PROGRAM, IN_PLACE, "$a " + line, file);
    }

    private static String escapePattern(String text) {
        return text.replaceAll("[\\\\/.*^$\\[\\]]", "\\\\$0");
    }

    private static String escapeValue(String text) {
        return text.replaceAll("[\\\\/&]", "\\\\$0");
    }
}
