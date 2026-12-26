package fr.twidev.dynamix.cloudinit;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.command.linux.Coreutils;
import fr.twidev.dynamix.command.linux.Shell;
import fr.twidev.dynamix.common.RemotePath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * What a server does on its first boot: packages first, then sections of commands in order.
 *
 * <pre>{@code
 * CloudInit script = CloudInit.builder()
 *         .packages("ufw")
 *         .section("Firewall")
 *         .run(Ufw.allowPort(Port.SSH, Ipv4Subnet.EVERYWHERE))
 *         .run(Ufw.enable())
 *         .build();
 * }</pre>
 *
 * <p>The first command that fails stops the script: a server is either fully set up or does not start
 * anything.
 */
public final class CloudInit {

    /**
     * A titled group of commands.
     *
     * @param title    what the commands do, in a few words
     * @param commands commands, in order
     */
    public record Section(String title, List<Command> commands) {

        /**
         * Copies the commands, so that the section never changes.
         *
         * @param title    what the commands do, in a few words
         * @param commands commands, in order
         */
        public Section {
            commands = List.copyOf(commands);
        }
    }

    private final List<String> packages;
    private final List<RemoteFile> stagedFiles;
    private final List<Section> sections;

    private CloudInit(Builder builder) {
        this.packages = List.copyOf(builder.packages);
        this.stagedFiles = List.copyOf(builder.stagedFiles);
        this.sections = builder.allSections();
    }

    /**
     * Starts an empty script.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Packages installed before the first command.
     *
     * @return the names of the packages, in the order they were added
     */
    public List<String> packages() {
        return packages;
    }

    /**
     * Files as cloud-init writes them, before the commands move them to their final place.
     *
     * @return the files at their temporary place
     */
    List<RemoteFile> stagedFiles() {
        return stagedFiles;
    }

    /**
     * Returns the sections, including those added at the start and at the end of every script.
     *
     * @return the sections, in the order they run
     */
    public List<Section> sections() {
        return sections;
    }

    /**
     * Every command, in order.
     *
     * @return the commands of all the sections
     */
    public Stream<Command> commands() {
        return sections.stream().flatMap(section -> section.commands().stream());
    }

    /**
     * Writes the document understood by cloud-init. It contains the secrets of the files.
     *
     * @return the YAML document
     */
    public String render() {
        return CloudInitWriter.write(this);
    }

    /**
     * Collects the parts of the script.
     */
    public static final class Builder {

        /** In memory, so that a secret waiting to be installed never touches the disk. */
        private static final RemotePath STAGING = RemotePath.of("/run/dynamix");
        private static final String FIRST_SECTION = "Stop at the first error";
        private static final String LAST_SECTION = "Clean-up";

        private final Set<String> packages = new LinkedHashSet<>();
        private final List<RemoteFile> stagedFiles = new ArrayList<>();
        private final Map<String, List<Command>> sections = new LinkedHashMap<>();
        private List<Command> current;

        private Builder() {
        }

        /**
         * Adds packages of the distribution.
         *
         * @param names names of the packages, ignored if they were already added
         * @return this builder
         */
        public Builder packages(String... names) {
            packages.addAll(Arrays.asList(names));
            return this;
        }

        /**
         * Starts a section, or goes back to it. The next commands belong to it.
         *
         * @param title title written above the commands
         * @return this builder
         */
        public Builder section(String title) {
            current = sections.computeIfAbsent(title, key -> new ArrayList<>());
            return this;
        }

        /**
         * Adds a command to the current section.
         *
         * @param command command to run
         * @return this builder
         * @throws IllegalStateException if no section was started
         */
        public Builder run(Command command) {
            if (current == null) {
                throw new IllegalStateException("A command must belong to a section");
            }
            current.add(command);
            return this;
        }

        /**
         * Adds several commands to the current section.
         *
         * @param commands commands to run, in order
         * @return this builder
         * @throws IllegalStateException if no section was started
         */
        public Builder run(List<Command> commands) {
            commands.forEach(this::run);
            return this;
        }

        /**
         * Creates a file at this point of the script.
         *
         * <p>cloud-init writes files before anything else, when the packages, their users and their
         * directories do not exist yet. The file therefore waits aside until its turn comes.
         *
         * @param file file to create
         * @return this builder
         * @throws IllegalStateException if no section was started
         */
        public Builder install(RemoteFile file) {
            RemotePath staged = STAGING.resolve(stagedFiles.size() + "-" + file.path().fileName());
            run(Coreutils.install(staged, file.path(), file.owner(), file.mode().octal()));
            stagedFiles.add(RemoteFile.staged(staged, file.content()));
            return this;
        }

        /**
         * Finishes the script.
         *
         * @return the script, which later changes to the builder do not affect
         */
        public CloudInit build() {
            return new CloudInit(this);
        }

        private List<Section> allSections() {
            List<Section> all = new ArrayList<>();
            all.add(new Section(FIRST_SECTION, List.of(Shell.stopOnError())));
            sections.forEach((title, commands) -> all.add(new Section(title, commands)));
            if (!stagedFiles.isEmpty()) {
                all.add(new Section(LAST_SECTION, List.of(Coreutils.deleteDirectory(STAGING))));
            }
            return List.copyOf(all);
        }
    }
}
