package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.common.DynamixException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Blueprint of a node.
 *
 * <pre>{@code
 * NodeTemplate event = NodeTemplate.named("event")
 *         .volume(101)
 *         .sshKey("admin")
 *         .cloudNetTask("Event")
 *         .step(ProvisioningStep.of("Monitoring", (node, script) -> script.packages("prometheus-node-exporter")))
 *         .build();
 * }</pre>
 *
 * @param name         name used in the shell, in server names and in labels
 * @param volumeId     Hetzner volume holding the files copied to the node on its first boot
 * @param sshKeyName   name of the SSH key installed on the server
 * @param cloudNetTask CloudNet task started on the node once it is up
 * @param steps        stages of the first boot, in order
 */
public record NodeTemplate(
        String name, long volumeId, String sshKeyName, String cloudNetTask, List<ProvisioningStep> steps) {

    /** The name is part of a host name, which has a limited length and few allowed characters. */
    private static final Pattern NAME = Pattern.compile("[a-z0-9]([a-z0-9-]{0,28}[a-z0-9])?");
    /** A space or a line break here would become another CloudNet command. */
    private static final Pattern TASK = Pattern.compile("[\\w-]+");

    /**
     * Checks every setting, and copies the steps.
     *
     * @param name         name used in the shell, in server names and in labels
     * @param volumeId     Hetzner volume holding the files copied to the node on its first boot
     * @param sshKeyName   name of the SSH key installed on the server
     * @param cloudNetTask CloudNet task started on the node once it is up
     * @param steps        stages of the first boot, in order
     * @throws DynamixException if a setting is missing or invalid
     */
    public NodeTemplate {
        requireMatch(NAME, name, "a template name");
        requireMatch(TASK, cloudNetTask, "a CloudNet task");
        if (sshKeyName == null || sshKeyName.isBlank()) {
            throw new DynamixException("Template '" + name + "' needs an SSH key");
        }
        if (volumeId <= 0) {
            throw new DynamixException("Template '" + name + "' needs a volume");
        }
        steps = List.copyOf(steps);
    }

    /**
     * Starts a template that sets nodes up in the {@linkplain StandardSteps#all() standard way}.
     *
     * @param name name of the template: lower case letters, digits and dashes, 30 characters at most
     * @return a new builder
     */
    public static Builder named(String name) {
        return new Builder(name);
    }

    private static void requireMatch(Pattern pattern, String value, String description) {
        if (value == null || !pattern.matcher(value).matches()) {
            throw new DynamixException("'" + value + "' is not " + description);
        }
    }

    /**
     * Collects the settings of a template.
     */
    public static final class Builder {

        private final String name;
        private long volumeId;
        private String sshKeyName;
        private String cloudNetTask;
        private final List<ProvisioningStep> steps = new ArrayList<>(StandardSteps.all());

        private Builder(String name) {
            this.name = name;
        }

        /**
         * Sets the volume the files of the node come from. Required.
         *
         * @param id id of the volume at Hetzner
         * @return this builder
         */
        public Builder volume(long id) {
            volumeId = id;
            return this;
        }

        /**
         * Sets the SSH key that gives access to the server. Required.
         *
         * @param keyName name of the key at Hetzner
         * @return this builder
         */
        public Builder sshKey(String keyName) {
            sshKeyName = keyName;
            return this;
        }

        /**
         * Sets the CloudNet task started on the node. Required.
         *
         * @param task name of the task: letters, digits, dashes and underscores
         * @return this builder
         */
        public Builder cloudNetTask(String task) {
            cloudNetTask = task;
            return this;
        }

        /**
         * Adds a step after the existing ones.
         *
         * @param step step to run last
         * @return this builder
         */
        public Builder step(ProvisioningStep step) {
            steps.add(step);
            return this;
        }

        /**
         * Replaces every step, including the standard ones.
         *
         * @param newSteps every step to run, in order
         * @return this builder
         */
        public Builder steps(List<ProvisioningStep> newSteps) {
            steps.clear();
            steps.addAll(newSteps);
            return this;
        }

        /**
         * Finishes the template.
         *
         * @return the template
         * @throws DynamixException if a setting is missing or invalid
         */
        public NodeTemplate build() {
            return new NodeTemplate(name, volumeId, sshKeyName, cloudNetTask, steps);
        }
    }
}
