package fr.twidev.dynamix.node;

import fr.twidev.dynamix.TestFixtures;
import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.network.Ipv4Subnet;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NodeNetworkTest {

    private final NodeNetwork network = new NodeNetwork(TestFixtures.NETWORK, TestFixtures.MASTER.serviceIp());

    @Test
    void derivesTheLinkFromTheId() {
        NodeLink link = network.linkOf(new NodeId(7));

        assertEquals("192.168.7.0/30", link.subnet().toString());
        assertEquals("192.168.7.1", link.gateway().toString());
        assertEquals("192.168.7.2", link.node().toString());
    }

    @Test
    void startsAtTwoAndFillsGaps() {
        assertEquals(new NodeId(2), network.nextFreeId(Set.of()));
        assertEquals(new NodeId(3), network.nextFreeId(Set.of(new NodeId(2), new NodeId(4))));
    }

    @Test
    void neverGivesAwayTheBlockOfTheServices() {
        assertEquals(new NodeId(124), network.nextFreeId(ids(2, 122)));
    }

    @Test
    void failsWhenFull() {
        assertThrows(DynamixException.class, () -> network.nextFreeId(ids(2, 254)));
    }

    @Test
    void refusesNetworkOfAnotherSize() {
        assertThrows(DynamixException.class,
                () -> new NodeNetwork(Ipv4Subnet.parse("10.0.0.0/8"), TestFixtures.MASTER.serviceIp()));
    }

    private static Set<NodeId> ids(int first, int last) {
        return IntStream.rangeClosed(first, last).mapToObj(NodeId::new).collect(Collectors.toSet());
    }
}
