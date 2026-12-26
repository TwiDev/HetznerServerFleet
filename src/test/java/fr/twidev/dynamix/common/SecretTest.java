package fr.twidev.dynamix.common;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecretTest {

    private final Secret secret = new Secret("hunter2");

    @Test
    void isMaskedWhereverItIsPrinted() {
        assertEquals("********", secret.toString());
        assertEquals("{password=********}", Map.of("password", secret).toString());
    }

    @Test
    void isRevealedOnDemand() {
        assertEquals("hunter2", secret.reveal());
    }
}
