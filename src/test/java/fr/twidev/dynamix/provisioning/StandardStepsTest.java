package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.TestFixtures;
import fr.twidev.dynamix.cloudinit.CloudInit;
import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.common.MemorySize;
import fr.twidev.dynamix.common.Secret;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.node.NodeId;
import fr.twidev.dynamix.node.NodeNetwork;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StandardStepsTest {

    /** The whole script, kept in a file so that any change to it shows up in a review. */
    private static final Path EXPECTED = Path.of("src/test/resources/standard-node.yaml");

    @Test
    void writesTheExpectedScript() throws IOException {
        assertEquals(Files.readString(EXPECTED), Provisioner.scriptFor(contextOf(TestFixtures.BASIC)).render());
    }

    @Test
    void closesTheFirewallBeforeStartingAnything() {
        List<String> commands = Provisioner.scriptFor(contextOf(TestFixtures.BASIC))
                .commands().map(Command::toString).toList();

        int firewall = commands.indexOf("ufw --force enable");
        int launch = commands.stream().filter(line -> line.contains("launcher.jar")).mapToInt(commands::indexOf)
                .findFirst().orElseThrow();
        assertTrue(firewall > 0 && firewall < launch);
    }

    @Test
    void runsTheStepsOfATemplateAfterTheStandardOnes() {
        NodeTemplate template = NodeTemplate.named("event").volume(7).sshKey("admin").cloudNetTask("Event")
                .step(ProvisioningStep.of("Greeting", (node, script) -> script
                        .packages("cowsay")
                        .run(Command.of("cowsay", node.id().nodeName()))))
                .build();

        CloudInit script = Provisioner.scriptFor(contextOf(template));

        assertTrue(script.packages().contains("cowsay"));
        assertEquals(new CloudInit.Section("Greeting", List.of(Command.of("cowsay", "Node-2"))),
                script.sections().get(StandardSteps.all().size() + 1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"World 99", "World\ncluster remove Node-3", "", "World;id"})
    void refusesATaskThatCouldHideAnotherCommand(String task) {
        NodeTemplate.Builder template = NodeTemplate.named("event").volume(7).sshKey("admin").cloudNetTask(task);

        assertThrows(DynamixException.class, template::build);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Event", "-event", "event_1", "", "a-name-that-is-much-too-long-for-a-host"})
    void refusesANameThatIsNotAHostName(String name) {
        NodeTemplate.Builder template = NodeTemplate.named(name).volume(7).sshKey("admin").cloudNetTask("Event");

        assertThrows(DynamixException.class, template::build);
    }

    private static ProvisioningContext contextOf(NodeTemplate template) {
        NodeId id = new NodeId(2);
        return new ProvisioningContext(
                id,
                template,
                new NodeNetwork(TestFixtures.NETWORK, TestFixtures.MASTER.serviceIp()).linkOf(id),
                MemorySize.ofGigabytes(7),
                ServerImage.DEBIAN_12,
                TestFixtures.MASTER.publicIp(),
                TestFixtures.MASTER.serviceIp(),
                Ipv4Subnet.EVERYWHERE,
                new Secret(TestFixtures.REDIS_PASSWORD));
    }
}
