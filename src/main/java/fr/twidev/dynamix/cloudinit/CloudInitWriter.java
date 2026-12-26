package fr.twidev.dynamix.cloudinit;

import fr.twidev.dynamix.command.Command;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.DumperOptions.FlowStyle;
import org.yaml.snakeyaml.DumperOptions.ScalarStyle;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Writes a {@link CloudInit} as YAML.
 *
 * <p>The document is built from typed nodes rather than from text, so any value is quoted correctly.
 * Commands are written as lists: cloud-init then quotes every word before giving them to a shell.
 */
final class CloudInitWriter {

    private static final String HEADER = "#cloud-config\n";
    private static final int INDENT = 2;

    private CloudInitWriter() {
    }

    /**
     * Writes a script as a cloud-init document.
     *
     * @param script script to write
     * @return the YAML document, starting with the header cloud-init requires
     */
    static String write(CloudInit script) {
        List<NodeTuple> settings = new ArrayList<>();
        settings.add(entry("ssh_pwauth", bool(false)));
        if (!script.packages().isEmpty()) {
            settings.add(entry("package_update", bool(true)));
            settings.add(entry("packages", list(script.packages().stream().map(CloudInitWriter::text))));
        }
        if (!script.stagedFiles().isEmpty()) {
            settings.add(entry("write_files", list(script.stagedFiles().stream().map(CloudInitWriter::file))));
        }

        StringBuilder document = new StringBuilder(HEADER)
                .append(yaml(new MappingNode(Tag.MAP, settings, FlowStyle.BLOCK)))
                .append("runcmd:\n");
        for (CloudInit.Section section : script.sections()) {
            document.append(section.commands().isEmpty() ? "" : commands(section));
        }
        return document.toString();
    }

    /** SnakeYAML misplaces the comments of such lists, so each section is written on its own. */
    private static String commands(CloudInit.Section section) {
        String title = section.title().replaceAll("\\R", " ");
        return "\n  # " + title + "\n" + yaml(list(section.commands().stream().map(CloudInitWriter::command)));
    }

    private static Node file(RemoteFile file) {
        return new MappingNode(Tag.MAP, List.of(
                entry("path", text(file.path().value())),
                entry("owner", text(file.owner() + ":" + file.owner())),
                entry("permissions", quoted(file.mode().octal())),
                entry("content", new ScalarNode(Tag.STR, file.content(), null, null, ScalarStyle.LITERAL))),
                FlowStyle.BLOCK);
    }

    private static Node command(Command command) {
        return new SequenceNode(Tag.SEQ, command.words().stream().map(CloudInitWriter::text).toList(), FlowStyle.FLOW);
    }

    private static NodeTuple entry(String key, Node value) {
        return new NodeTuple(text(key), value);
    }

    private static Node list(Stream<Node> items) {
        return new SequenceNode(Tag.SEQ, items.toList(), FlowStyle.BLOCK);
    }

    private static Node bool(boolean value) {
        return new ScalarNode(Tag.BOOL, String.valueOf(value), null, null, ScalarStyle.PLAIN);
    }

    /** Plain when YAML would read the same text back, quoted otherwise. */
    private static Node text(String value) {
        boolean control = value.chars().anyMatch(Character::isISOControl);
        return new ScalarNode(Tag.STR, value, null, null, control ? ScalarStyle.DOUBLE_QUOTED : ScalarStyle.PLAIN);
    }

    private static Node quoted(String value) {
        return new ScalarNode(Tag.STR, value, null, null, ScalarStyle.SINGLE_QUOTED);
    }

    private static String yaml(Node node) {
        StringWriter output = new StringWriter();
        new Yaml(options()).serialize(node, output);
        return output.toString();
    }

    private static DumperOptions options() {
        DumperOptions options = new DumperOptions();
        options.setIndent(INDENT);
        options.setIndicatorIndent(INDENT);
        options.setIndentWithIndicator(true);
        options.setSplitLines(false);
        return options;
    }
}
