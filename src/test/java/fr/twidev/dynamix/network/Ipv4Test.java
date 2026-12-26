package fr.twidev.dynamix.network;

import fr.twidev.dynamix.common.DynamixException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Ipv4Test {

    @ParameterizedTest
    @ValueSource(strings = {"0.0.0.0", "192.168.123.1", "255.255.255.255"})
    void readsAndWritesAddresses(String text) {
        assertEquals(text, Ipv4Address.parse(text).toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "example.org", "1.2.3", "1.2.3.256", "1.2.3.4.5", "01.2.3.4", "1.2.3.4 "})
    void refusesAnythingElse(String text) {
        assertThrows(DynamixException.class, () -> Ipv4Address.parse(text));
    }

    @Test
    void carriesFromOneByteToTheNext() {
        assertEquals("10.0.1.4", Ipv4Address.parse("10.0.0.250").plus(10).toString());
    }

    @Test
    void knowsWhatARangeContains() {
        Ipv4Subnet range = Ipv4Subnet.parse("192.168.4.0/22");

        assertTrue(range.contains(Ipv4Address.parse("192.168.7.255")));
        assertFalse(range.contains(Ipv4Address.parse("192.168.8.0")));
        assertTrue(Ipv4Subnet.EVERYWHERE.contains(Ipv4Address.parse("255.1.2.3")));
    }

    @Test
    void dividesARange() {
        assertEquals("192.168.7.0/24", Ipv4Subnet.parse("192.168.0.0/16").divide(7, 24).toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"192.168.0.0", "192.168.0.0/33", "192.168.0.1/16", "192.168.0.0/", "x/16", "1.2.3.4/5/6"})
    void refusesInvalidRanges(String text) {
        assertThrows(DynamixException.class, () -> Ipv4Subnet.parse(text));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 65_536})
    void refusesInvalidPorts(int number) {
        assertThrows(DynamixException.class, () -> new Port(number));
    }
}
