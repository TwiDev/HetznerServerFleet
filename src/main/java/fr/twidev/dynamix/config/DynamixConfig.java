package fr.twidev.dynamix.config;

import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.common.Secret;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.provisioning.NodeTemplate;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Immutable configuration.
 *
 * <p>Everything that can be shared lives in a properties file. Secrets are only read from the
 * environment, so they never end up next to the code.
 *
 * @param hetznerToken  token of the Hetzner Cloud API
 * @param redisPassword password of the shared Redis
 * @param hetzner       where the servers are created, and with which system
 * @param master        addresses of the master
 * @param cloudNet      how to reach the CloudNet master
 * @param network       range of the private network
 * @param sshSource     addresses allowed to log in to the nodes
 * @param watchInterval time between two checks of the watcher
 * @param templates     templates by name
 */
public record DynamixConfig(
        Secret hetznerToken,
        Secret redisPassword,
        HetznerSettings hetzner,
        MasterSettings master,
        CloudNetSettings cloudNet,
        Ipv4Subnet network,
        Ipv4Subnet sshSource,
        Duration watchInterval,
        Map<String, NodeTemplate> templates) {

    /**
     * Copies the templates, sorted by name.
     *
     * @param hetznerToken  token of the Hetzner Cloud API
     * @param redisPassword password of the shared Redis
     * @param hetzner       where the servers are created, and with which system
     * @param master        addresses of the master
     * @param cloudNet      how to reach the CloudNet master
     * @param network       range of the private network
     * @param sshSource     addresses allowed to log in to the nodes
     * @param watchInterval time between two checks of the watcher
     * @param templates     templates by name
     */
    public DynamixConfig {
        templates = Collections.unmodifiableMap(new TreeMap<>(templates));
    }

    /**
     * Reads and validates the configuration.
     *
     * @param file        properties file
     * @param environment environment variables, usually {@link System#getenv()}
     * @return the configuration
     * @throws DynamixException if the file cannot be read, or if a value is missing or invalid
     */
    public static DynamixConfig load(Path file, Map<String, String> environment) {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            throw new DynamixException("cannot read " + file.toAbsolutePath(), e);
        }
        return new ConfigReader(properties, environment).read();
    }

    /**
     * Returns this configuration with one more template, or with a template replaced.
     *
     * @param template template to add
     * @return a new configuration, this one being unchanged
     */
    public DynamixConfig withTemplate(NodeTemplate template) {
        Map<String, NodeTemplate> all = new TreeMap<>(templates);
        all.put(template.name(), template);
        return new DynamixConfig(hetznerToken, redisPassword, hetzner, master, cloudNet, network, sshSource,
                watchInterval, all);
    }
}
