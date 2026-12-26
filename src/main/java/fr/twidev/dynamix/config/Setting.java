package fr.twidev.dynamix.config;

import java.util.Optional;

/**
 * Entries of the configuration file, apart from the templates.
 */
enum Setting {

    /** Data center the servers are created in. */
    HETZNER_LOCATION("hetzner.location", "nbg1"),
    /** System of the servers. */
    HETZNER_IMAGE("hetzner.image", "debian-12"),

    /** Public address the nodes open their tunnel to. */
    MASTER_PUBLIC_IP("master.public-ip"),
    /** Local address the master sends its tunnel traffic from. */
    MASTER_TUNNEL_IP("master.tunnel-ip"),
    /** Internal address of the shared services. */
    MASTER_SERVICE_IP("master.service-ip"),

    /** Range of the private network. */
    NETWORK_RANGE("network.range", "192.168.0.0/16"),
    /** Addresses allowed to log in to the nodes. */
    SSH_SOURCE("firewall.ssh-source", "0.0.0.0/0"),

    /** Session the console of the CloudNet master runs in. */
    CLOUDNET_SCREEN_SESSION("cloudnet.screen-session", "CloudNet"),
    /** Port the CloudNet nodes listen on. */
    CLOUDNET_NODE_PORT("cloudnet.node-port", "1410"),

    /** Time between two checks of the nodes. */
    WATCH_INTERVAL_SECONDS("watch.interval-seconds", "60");

    private final String key;
    private final String defaultValue;

    Setting(String key) {
        this(key, null);
    }

    Setting(String key, String defaultValue) {
        this.key = key;
        this.defaultValue = defaultValue;
    }

    /**
     * Returns the name of the entry in the file.
     *
     * @return the key
     */
    String key() {
        return key;
    }

    /**
     * Value used when the entry is absent, if the entry is optional.
     *
     * @return the default value, or nothing if the entry is required
     */
    Optional<String> defaultValue() {
        return Optional.ofNullable(defaultValue);
    }
}
