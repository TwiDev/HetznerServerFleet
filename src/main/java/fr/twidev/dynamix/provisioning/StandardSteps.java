package fr.twidev.dynamix.provisioning;

import java.util.List;

/**
 * The steps that turn an empty server into a CloudNet node.
 */
public final class StandardSteps {

    private StandardSteps() {
    }

    /**
     * Every standard step, in the order they depend on each other.
     *
     * @return the steps, as an unmodifiable list
     */
    public static List<ProvisioningStep> all() {
        return List.of(
                new TunnelStep(),
                new FirewallStep(),
                new RedisReplicaStep(),
                new CopyFilesStep(),
                new LocalSettingsStep(),
                new StartCloudNetStep());
    }
}
