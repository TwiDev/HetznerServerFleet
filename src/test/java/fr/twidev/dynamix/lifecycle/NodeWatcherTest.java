package fr.twidev.dynamix.lifecycle;

import fr.twidev.dynamix.TestFixtures;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NodeWatcherTest {

    @Test
    void keepsRunningAfterAFailure() throws InterruptedException {
        CountDownLatch checks = new CountDownLatch(3);
        NodeManager failing = new NodeManager(TestFixtures.config(), new FakeCloudProvider(), null) {
            @Override
            public void cleanUpVanishedNodes() {
                checks.countDown();
                throw new IllegalStateException("Hetzner is down");
            }
        };

        try (NodeWatcher watcher = new NodeWatcher(failing, Duration.ofMillis(5))) {
            watcher.start();
            assertTrue(checks.await(5, TimeUnit.SECONDS));
        }
    }
}
