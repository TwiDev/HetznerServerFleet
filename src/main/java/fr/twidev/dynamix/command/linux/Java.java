package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.MemorySize;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Java programs. */
public final class Java {

    /** Package of the distribution that provides it. */
    public static final String PACKAGE = "openjdk-17-jdk";

    private Java() {
    }

    /**
     * Runs a jar with the G1 garbage collector.
     *
     * @param jar      path of the jar, relative to the directory the command runs in
     * @param minHeap  memory taken from the start
     * @param maxHeap  memory never exceeded
     * @param maxPause longest pause the garbage collector should aim for
     * @return the command
     */
    public static Command runJar(String jar, MemorySize minHeap, MemorySize maxHeap, Duration maxPause) {
        return Command.of("java",
                "-XX:+UseG1GC",
                "-XX:MaxGCPauseMillis=" + maxPause.toMillis(),
                "-Dfile.encoding=" + StandardCharsets.UTF_8,
                "-Xms" + minHeap.megabytes() + "M",
                "-Xmx" + maxHeap.megabytes() + "M",
                "-jar", jar);
    }
}
