package fr.twidev.dynamix.cluster;

import fr.twidev.dynamix.TestFixtures;
import fr.twidev.dynamix.command.CommandFailedException;
import fr.twidev.dynamix.command.RecordingCommandRunner;
import fr.twidev.dynamix.node.Node;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClusterMembershipTest {

    private static final String RULE = "PREROUTING --in-interface gre5 --destination 192.168.5.1"
            + " --jump DNAT --to-destination 192.168.123.1";
    private static final String FLOW = "--proto gre --src 172.31.0.1 --srckey 0x0 --dst 198.51.100.5 --dstkey 0x0";

    private final RecordingCommandRunner runner = new RecordingCommandRunner();
    private final ClusterMembership cluster = new ClusterMembership(
            new TunnelManager(runner, TestFixtures.MASTER), new CloudNetConsole(runner, TestFixtures.CLOUD_NET));
    private final Node node = TestFixtures.node(5);

    @Test
    void replacesAnyLeftoverWhenJoining() {
        cluster.join(node);

        assertEquals(List.of(
                "/usr/sbin/iptables --table nat --delete " + RULE,
                "ip link delete gre5",
                "ip tunnel add gre5 mode gre remote 198.51.100.5 local 172.31.0.1 ttl 255",
                "ip addr add 192.168.5.1/30 dev gre5",
                "ip link set dev gre5 up",
                "/usr/sbin/iptables --table nat --append " + RULE,
                "/usr/sbin/conntrack --delete " + FLOW,
                "/usr/sbin/conntrack --create " + FLOW + " --timeout 600",
                "screen -S CloudNet -X stuff cluster remove Node-5",
                "screen -S CloudNet -X stuff cluster add Node-5 192.168.5.2:1410"),
                runner.commands());
    }

    @Test
    void removesEverythingWhenLeaving() {
        cluster.leave(node);

        assertEquals(List.of(
                "screen -S CloudNet -X stuff cluster remove Node-5",
                "/usr/sbin/iptables --table nat --delete " + RULE,
                "ip link delete gre5"),
                runner.commands());
    }

    @Test
    void ignoresMissingLeftovers() {
        runner.failOn("delete");

        assertDoesNotThrow(() -> cluster.join(node));
    }

    @Test
    void undoesWhatWasDoneWhenJoiningFails() {
        runner.failOn("cluster add");

        assertThrows(CommandFailedException.class, () -> cluster.join(node));

        assertEquals("ip link delete gre5", runner.lastCommand());
    }

    @Test
    void closesTheTunnelEvenIfTheConsoleDoesNotAnswer() {
        runner.failOn("screen");

        cluster.leave(node);

        assertEquals("ip link delete gre5", runner.lastCommand());
    }
}
