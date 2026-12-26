package fr.twidev.dynamix;

import fr.twidev.dynamix.common.Secret;
import fr.twidev.dynamix.config.CloudNetSettings;
import fr.twidev.dynamix.config.DynamixConfig;
import fr.twidev.dynamix.config.HetznerSettings;
import fr.twidev.dynamix.config.MasterSettings;
import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.network.Port;
import fr.twidev.dynamix.node.Node;
import fr.twidev.dynamix.node.NodeId;
import fr.twidev.dynamix.node.NodeNetwork;
import fr.twidev.dynamix.provisioning.NodeTemplate;
import fr.twidev.dynamix.provisioning.ServerImage;

import java.time.Duration;
import java.util.Map;

/** Values shared by the tests. */
public final class TestFixtures {

    public static final String REDIS_PASSWORD = "test-password";
    public static final MasterSettings MASTER = new MasterSettings(
            Ipv4Address.parse("203.0.113.10"), Ipv4Address.parse("172.31.0.1"), Ipv4Address.parse("192.168.123.1"));
    public static final CloudNetSettings CLOUD_NET = new CloudNetSettings("CloudNet", new Port(1410));
    public static final Ipv4Subnet NETWORK = Ipv4Subnet.parse("192.168.0.0/16");
    public static final NodeTemplate BASIC =
            NodeTemplate.named("basic").volume(42).sshKey("admin").cloudNetTask("World").build();

    private TestFixtures() {
    }

    public static DynamixConfig config() {
        return new DynamixConfig(
                new Secret("test-token"),
                new Secret(REDIS_PASSWORD),
                new HetznerSettings("nbg1", ServerImage.DEBIAN_12),
                MASTER,
                CLOUD_NET,
                NETWORK,
                Ipv4Subnet.EVERYWHERE,
                Duration.ofMinutes(1),
                Map.of(BASIC.name(), BASIC));
    }

    public static Node node(int number) {
        NodeId id = new NodeId(number);
        return new Node(id, BASIC.name(), 1000 + number, "basic-" + number,
                Ipv4Address.parse("198.51.100." + number), new NodeNetwork(NETWORK, MASTER.serviceIp()).linkOf(id));
    }
}
