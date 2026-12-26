package fr.twidev.dynamix.lifecycle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Regularly looks for nodes that disappeared behind the back of Dynamix.
 */
public final class NodeWatcher implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(NodeWatcher.class);

    private final NodeManager nodes;
    private final Duration interval;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "node-watcher");
        thread.setDaemon(true);
        return thread;
    });

    /**
     * Creates a watcher, which does nothing until it is started.
     *
     * @param nodes    manager to call regularly
     * @param interval time between the end of a check and the start of the next one
     */
    public NodeWatcher(NodeManager nodes, Duration interval) {
        this.nodes = nodes;
        this.interval = interval;
    }

    /** Starts checking, right away and then at each interval. */
    public void start() {
        scheduler.scheduleWithFixedDelay(this::check, 0, interval.toMillis(), TimeUnit.MILLISECONDS);
    }

    /** Stops checking. A check in progress is interrupted. */
    @Override
    public void close() {
        scheduler.shutdownNow();
    }

    private void check() {
        try {
            nodes.cleanUpVanishedNodes();
        } catch (RuntimeException e) {
            // An exception leaving this method would silently cancel every later check.
            LOGGER.warn("Cannot check the nodes, trying again in {} s: {}", interval.toSeconds(), e.getMessage());
        }
    }
}
