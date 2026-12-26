package fr.twidev.dynamix.config;

import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.common.Secret;
import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.network.Port;
import fr.twidev.dynamix.provisioning.NodeTemplate;
import fr.twidev.dynamix.provisioning.ServerImage;

import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Turns raw properties and environment variables into a validated {@link DynamixConfig}.
 */
final class ConfigReader {

    private static final String TOKEN_VARIABLE = "HCLOUD_TOKEN";
    private static final String REDIS_PASSWORD_VARIABLE = "DYNAMIX_REDIS_PASSWORD";

    /** The password is written to redis.conf, where spaces, quotes and '#' have a meaning. */
    private static final Pattern REDIS_PASSWORD = Pattern.compile("[^\\s\"'\\\\#]+");

    private final Properties properties;
    private final Map<String, String> environment;

    /**
     * Prepares the reading of a configuration.
     *
     * @param properties  content of the configuration file
     * @param environment environment variables, where the secrets are
     */
    ConfigReader(Properties properties, Map<String, String> environment) {
        this.properties = properties;
        this.environment = environment;
    }

    /**
     * Reads everything.
     *
     * @return the configuration, complete and valid
     * @throws DynamixException if a value is missing or invalid, with a message naming it
     */
    DynamixConfig read() {
        return new DynamixConfig(
                secret(TOKEN_VARIABLE),
                redisPassword(),
                new HetznerSettings(
                        read(Setting.HETZNER_LOCATION, Function.identity()),
                        read(Setting.HETZNER_IMAGE, ServerImage::parse)),
                new MasterSettings(
                        read(Setting.MASTER_PUBLIC_IP, Ipv4Address::parse),
                        read(Setting.MASTER_TUNNEL_IP, Ipv4Address::parse),
                        read(Setting.MASTER_SERVICE_IP, Ipv4Address::parse)),
                new CloudNetSettings(
                        read(Setting.CLOUDNET_SCREEN_SESSION, Function.identity()),
                        read(Setting.CLOUDNET_NODE_PORT, text -> new Port(Math.toIntExact(positive(text))))),
                read(Setting.NETWORK_RANGE, Ipv4Subnet::parse),
                read(Setting.SSH_SOURCE, Ipv4Subnet::parse),
                read(Setting.WATCH_INTERVAL_SECONDS, text -> Duration.ofSeconds(positive(text))),
                templates());
    }

    private Map<String, NodeTemplate> templates() {
        Map<String, NodeTemplate> templates = new TreeMap<>();
        for (String key : properties.stringPropertyNames()) {
            if (!key.startsWith(TemplateSetting.PREFIX)) {
                continue;
            }
            String name = TemplateSetting.templateOf(key);
            if (name == null) {
                throw new DynamixException("'%s' is not a template entry, use one of %s"
                        .formatted(key, TemplateSetting.entries()));
            }
            templates.computeIfAbsent(name, this::template);
        }
        return templates;
    }

    private NodeTemplate template(String name) {
        return NodeTemplate.named(name)
                .volume(read(TemplateSetting.VOLUME_ID.keyFor(name), null, ConfigReader::positive))
                .sshKey(read(TemplateSetting.SSH_KEY.keyFor(name), null, Function.identity()))
                .cloudNetTask(read(TemplateSetting.CLOUDNET_TASK.keyFor(name), null, Function.identity()))
                .build();
    }

    private <T> T read(Setting setting, Function<String, T> parser) {
        return read(setting.key(), setting.defaultValue().orElse(null), parser);
    }

    /** Reads an entry, and names it if its value is wrong. */
    private <T> T read(String key, String defaultValue, Function<String, T> parser) {
        String text = properties.getProperty(key, defaultValue);
        if (text == null || text.isBlank()) {
            throw new DynamixException(key + " is missing");
        }
        try {
            return parser.apply(text.strip());
        } catch (DynamixException | ArithmeticException e) {
            throw new DynamixException(key + ": " + e.getMessage(), e);
        }
    }

    private Secret redisPassword() {
        Secret password = secret(REDIS_PASSWORD_VARIABLE);
        if (!REDIS_PASSWORD.matcher(password.reveal()).matches()) {
            throw new DynamixException(
                    REDIS_PASSWORD_VARIABLE + " must not contain spaces, quotes, backslashes or '#'");
        }
        return password;
    }

    private Secret secret(String variable) {
        String value = environment.getOrDefault(variable, "").strip();
        if (value.isEmpty()) {
            throw new DynamixException("environment variable " + variable + " is not set");
        }
        return new Secret(value);
    }

    private static long positive(String text) {
        try {
            long number = Long.parseLong(text);
            if (number > 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // Reported below, like the numbers that are too small.
        }
        throw new DynamixException("'" + text + "' is not a positive number");
    }
}
