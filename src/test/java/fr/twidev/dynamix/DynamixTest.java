package fr.twidev.dynamix;

import fr.twidev.dynamix.command.RecordingCommandRunner;
import fr.twidev.dynamix.command.linux.Ufw;
import fr.twidev.dynamix.config.DynamixConfig;
import fr.twidev.dynamix.lifecycle.FakeCloudProvider;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.network.Port;
import fr.twidev.dynamix.node.Node;
import fr.twidev.dynamix.provisioning.NodeTemplate;
import fr.twidev.dynamix.provisioning.ProvisioningStep;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Uses Dynamix as a library, like the example of the README. */
class DynamixTest {

    @Test
    void createsANodeFromATemplateWrittenInJava() {
        ProvisioningStep monitoring = ProvisioningStep.of("Monitoring", (node, script) -> script
                .packages("prometheus-node-exporter")
                .run(Ufw.allowPort(new Port(9100), Ipv4Subnet.parse("198.51.100.0/24"))));

        NodeTemplate event = NodeTemplate.named("event")
                .volume(101)
                .sshKey("admin")
                .cloudNetTask("Event")
                .step(monitoring)
                .build();

        DynamixConfig config = TestFixtures.config().withTemplate(event);
        FakeCloudProvider cloud = new FakeCloudProvider();
        try (Dynamix dynamix = Dynamix.start(config, cloud, new RecordingCommandRunner())) {
            Node node = dynamix.nodes().create("event", "cpx11");

            assertEquals(List.of(node), dynamix.nodes().list());
            assertTrue(cloud.lastSpec.userData().reveal().contains(
                    "[ufw, allow, from, 198.51.100.0/24, to, any, port, '9100', proto, tcp]"));

            dynamix.nodes().delete(node.id());
            assertTrue(cloud.servers.isEmpty());
        }
    }
}
