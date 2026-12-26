package fr.twidev.dynamix.config;

import fr.twidev.dynamix.TestFixtures;
import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.network.Port;
import fr.twidev.dynamix.provisioning.NodeTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DynamixConfigTest {

    private static final Path EXAMPLE = Path.of("dynamix.example.properties");
    private static final Map<String, String> SECRETS =
            Map.of("HCLOUD_TOKEN", "s3cret-token", "DYNAMIX_REDIS_PASSWORD", "s3cret-password");

    @TempDir
    private Path directory;

    @Test
    void readsTheExampleFile() {
        DynamixConfig config = DynamixConfig.load(EXAMPLE, SECRETS);

        assertEquals("s3cret-token", config.hetznerToken().reveal());
        assertEquals(TestFixtures.MASTER, config.master());
        assertEquals(new CloudNetSettings("CloudNet", new Port(1410)), config.cloudNet());
        assertEquals(TestFixtures.NETWORK, config.network());
        assertEquals(Ipv4Subnet.EVERYWHERE, config.sshSource());

        NodeTemplate basic = config.templates().get("basic");
        assertEquals(1, basic.volumeId());
        assertEquals("admin", basic.sshKeyName());
        assertEquals("World", basic.cloudNetTask());
    }

    @Test
    void readsSeveralTemplates() throws IOException {
        DynamixConfig config = load("""
                template.event.volume-id=7
                template.event.ssh-key=admin
                template.event.cloudnet-task=Event
                """);

        assertEquals(Set.of("basic", "event"), config.templates().keySet());
    }

    @Test
    void acceptsTemplatesWrittenInJava() {
        NodeTemplate event = NodeTemplate.named("event").volume(7).sshKey("admin").cloudNetTask("Event").build();

        DynamixConfig config = DynamixConfig.load(EXAMPLE, SECRETS).withTemplate(event);

        assertEquals(event, config.templates().get("event"));
        assertTrue(config.templates().containsKey("basic"));
    }

    @Test
    void neverPrintsSecrets() {
        assertFalse(DynamixConfig.load(EXAMPLE, SECRETS).toString().contains("s3cret"));
    }

    @Test
    void namesTheMissingSecret() {
        DynamixException e =
                assertThrows(DynamixException.class, () -> DynamixConfig.load(EXAMPLE, Map.of()));

        assertTrue(e.getMessage().contains("HCLOUD_TOKEN"));
    }

    @Test
    void reportsMissingFile() {
        assertThrows(DynamixException.class, () -> DynamixConfig.load(directory.resolve("none"), SECRETS));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "hetzner.image=windows",
        "master.public-ip=example.org",
        "master.public-ip=",
        "network.range=192.168.0.0",
        "firewall.ssh-source=everyone",
        "cloudnet.node-port=70000",
        "cloudnet.node-port=99999999999",
        "watch.interval-seconds=0",
        "template.basic.volume-id=none",
        "template.basic.cloudnet-task=World 2",
        "template.basic.unknown=1",
        "template.Bad_Name.volume-id=1",
        "template.empty.volume-id=1"
    })
    void namesTheInvalidEntry(String line) {
        DynamixException e = assertThrows(DynamixException.class, () -> load(line));

        assertFalse(e.getMessage().isBlank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"with space", "with\"quote", "with#hash", "with\nnewline"})
    void rejectsPasswordThatWouldBreakRedisSettings(String password) {
        Map<String, String> environment = Map.of("HCLOUD_TOKEN", "token", "DYNAMIX_REDIS_PASSWORD", password);

        assertThrows(DynamixException.class, () -> DynamixConfig.load(EXAMPLE, environment));
    }

    /** Loads the example file with extra lines; in a properties file, the last value wins. */
    private DynamixConfig load(String extraLines) throws IOException {
        Path file = directory.resolve("dynamix.properties");
        Files.writeString(file, Files.readString(EXAMPLE) + "\n" + extraLines);
        return DynamixConfig.load(file, SECRETS);
    }
}
