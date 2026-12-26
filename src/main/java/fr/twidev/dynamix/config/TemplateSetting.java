package fr.twidev.dynamix.config;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Entries describing a template, named {@code template.<name>.<entry>}.
 */
enum TemplateSetting {

    /** Volume holding the files of the node. */
    VOLUME_ID("volume-id"),
    /** SSH key installed on the server. */
    SSH_KEY("ssh-key"),
    /** CloudNet task started on the node. */
    CLOUDNET_TASK("cloudnet-task");

    /** Start of every entry about a template. */
    static final String PREFIX = "template.";

    private static final Pattern FORMAT = Pattern.compile("template\\.(?<name>[^.]+)\\.(?<entry>[^.]+)");

    private final String entry;

    TemplateSetting(String entry) {
        this.entry = entry;
    }

    /**
     * Returns the name of this entry in the file.
     *
     * @param template name of the template
     * @return the key
     */
    String keyFor(String template) {
        return PREFIX + template + "." + entry;
    }

    /**
     * Returns the template a key is about, or {@code null} if the key means nothing.
     *
     * @param key key found in the file
     * @return the name of the template, or {@code null}
     */
    static String templateOf(String key) {
        Matcher matcher = FORMAT.matcher(key);
        return matcher.matches() && entries().contains(matcher.group("entry")) ? matcher.group("name") : null;
    }

    /**
     * Lists the entries a template can have, for error messages.
     *
     * @return the last part of each key
     */
    static List<String> entries() {
        return Arrays.stream(values()).map(setting -> setting.entry).toList();
    }
}
