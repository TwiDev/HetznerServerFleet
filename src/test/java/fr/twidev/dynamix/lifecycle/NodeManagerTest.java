package fr.twidev.dynamix.lifecycle;

import fr.twidev.dynamix.TestFixtures;
import fr.twidev.dynamix.cloud.CloudProviderException;
import fr.twidev.dynamix.cloud.CloudServer;
import fr.twidev.dynamix.cluster.CloudNetConsole;
import fr.twidev.dynamix.cluster.ClusterMembership;
import fr.twidev.dynamix.cluster.TunnelManager;
import fr.twidev.dynamix.command.CommandFailedException;
import fr.twidev.dynamix.command.RecordingCommandRunner;
import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.node.Node;
import fr.twidev.dynamix.node.NodeId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NodeManagerTest {

    private static final NodeId FIRST = new NodeId(2);

    private final FakeCloudProvider cloud = new FakeCloudProvider();
    private final RecordingCommandRunner runner = new RecordingCommandRunner();
    private final NodeManager nodes = new NodeManager(TestFixtures.config(), cloud, new ClusterMembership(
            new TunnelManager(runner, TestFixtures.MASTER), new CloudNetConsole(runner, TestFixtures.CLOUD_NET)));

    @Test
    void createsNodeAndJoinsItToTheCluster() {
        Node node = nodes.create("basic", "cpx11");

        assertEquals("Node-2", node.name());
        assertEquals("192.168.2.2", node.link().node().toString());
        assertEquals(List.of("detach 42", "create"), cloud.changes);
        assertEquals(List.of(node), nodes.list());
        assertEquals("screen -S CloudNet -X stuff cluster add Node-2 192.168.2.2:1410", runner.lastCommand());
        assertTrue(cloud.lastSpec.name().length() <= 63, "a server name is a host name");
    }

    @Test
    void givesTheServerItsScript() {
        nodes.create("basic", "cpx11");
        String script = cloud.lastSpec.userData().reveal();

        assertTrue(script.contains("requirepass test-password"));
        assertTrue(script.contains("s/%dyna_memory%/1000/g"));
        assertFalse(cloud.lastSpec.toString().contains("test-password"));
    }

    @Test
    void previewsTheSameScriptWithoutSecretsNorChanges() {
        String preview = nodes.preview("basic", "cpx11").render();

        assertFalse(preview.contains("test-password"));
        assertEquals(List.of(), cloud.changes);
        assertEquals(List.of(), runner.commands());

        nodes.create("basic", "cpx11");
        assertEquals(cloud.lastSpec.userData().reveal(), preview.replace("********", "test-password"));
    }

    @Test
    void givesEachNodeItsOwnId() {
        nodes.create("basic", "cpx11");
        nodes.create("basic", "cpx11");
        nodes.delete(FIRST);
        nodes.create("basic", "cpx11");

        assertEquals(List.of(FIRST, new NodeId(3)), nodes.list().stream().map(Node::id).toList());
    }

    @Test
    void checksEverythingBeforeTouchingTheCloud() {
        assertThrows(DynamixException.class, () -> nodes.create("unknown", "cpx11"));
        assertThrows(DynamixException.class, () -> nodes.create("basic", "unknown"));
        assertThrows(DynamixException.class, () -> nodes.create("basic", "tiny"));

        assertEquals(List.of(), cloud.changes);
    }

    @Test
    void deletesTheServerOfANodeThatCannotJoin() {
        runner.failOn("cluster add");

        assertThrows(CommandFailedException.class, () -> nodes.create("basic", "cpx11"));

        assertEquals(List.of("detach 42", "create", "delete 1"), cloud.changes);
    }

    @Test
    void deletesTheServerWithoutPublicAddress() {
        cloud.withoutIpv4 = true;

        assertThrows(DynamixException.class, () -> nodes.create("basic", "cpx11"));

        assertTrue(cloud.servers.isEmpty());
    }

    @Test
    void deletesNodeEvenIfTheConsoleDoesNotAnswer() {
        nodes.create("basic", "cpx11");
        runner.failOn("screen");

        nodes.delete(FIRST);

        assertTrue(cloud.servers.isEmpty());
    }

    @Test
    void refusesToDeleteUnknownNode() {
        assertThrows(DynamixException.class, () -> nodes.delete(new NodeId(9)));

        assertEquals(List.of(), runner.commands());
    }

    @Test
    void ignoresServersWithInvalidLabels() {
        Optional<Ipv4Address> ip = Optional.of(Ipv4Address.parse("198.51.100.50"));
        cloud.servers.put(50L, new CloudServer(50, "none", ip, Map.of("dynamix", "true")));
        cloud.servers.put(51L, new CloudServer(51, "bad", ip,
                Map.of("dynamix", "true", "type", "basic", "uniqueId", "999")));

        assertEquals(List.of(), nodes.list());
    }

    @Test
    void cleansUpOnceAfterServerDeletedElsewhere() {
        nodes.create("basic", "cpx11");
        nodes.cleanUpVanishedNodes();
        runner.clear();

        cloud.servers.clear();
        nodes.cleanUpVanishedNodes();
        assertEquals("ip link delete gre2", runner.lastCommand());

        runner.clear();
        nodes.cleanUpVanishedNodes();
        assertEquals(List.of(), runner.commands());
    }

    @Test
    void keepsTheTunnelOfANodeThatReusesAnId() {
        nodes.create("basic", "cpx11");
        nodes.cleanUpVanishedNodes();
        cloud.servers.clear();
        nodes.create("basic", "cpx11");
        runner.clear();

        nodes.cleanUpVanishedNodes();

        assertEquals(List.of(), runner.commands());
    }

    @Test
    void doesNotCleanUpWhenTheProviderIsUnreachable() {
        nodes.create("basic", "cpx11");
        nodes.cleanUpVanishedNodes();
        runner.clear();

        cloud.unreachable = true;
        assertThrows(CloudProviderException.class, nodes::cleanUpVanishedNodes);
        cloud.unreachable = false;
        nodes.cleanUpVanishedNodes();

        assertEquals(List.of(), runner.commands());
    }
}
