package fr.twidev.dynamix.command;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * {@link CommandRunner} backed by real processes.
 */
public final class ProcessCommandRunner implements CommandRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProcessCommandRunner.class);
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    /** Everything else, starting with the secrets of Dynamix, is hidden from the commands. */
    private static final Set<String> INHERITED_VARIABLES =
            Set.of("PATH", "HOME", "USER", "LOGNAME", "LANG", "LC_ALL", "TERM", "SCREENDIR");

    private final Duration timeout;

    /** Creates a runner that gives each command 15 seconds to finish. */
    public ProcessCommandRunner() {
        this(DEFAULT_TIMEOUT);
    }

    /**
     * Creates a runner with a chosen time limit.
     *
     * @param timeout time after which a command is killed
     */
    public ProcessCommandRunner(Duration timeout) {
        this.timeout = timeout;
    }

    @Override
    public CommandResult run(Command command) {
        try {
            // A file rather than a pipe: a pipe would block the timeout for as long as it stays open.
            Path output = Files.createTempFile("dynamix-", ".log");
            try {
                int exitCode = execute(command, output);
                CommandResult result = new CommandResult(
                        exitCode, new String(Files.readAllBytes(output), StandardCharsets.UTF_8).strip());
                LOGGER.debug("'{}' exited with code {}: {}", command, exitCode, result.output());
                return result;
            } finally {
                Files.deleteIfExists(output);
            }
        } catch (IOException e) {
            throw new CommandFailedException("Cannot run '%s': %s".formatted(command, e.getMessage()), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CommandFailedException("Interrupted while running '%s'".formatted(command), e);
        }
    }

    private int execute(Command command, Path output) throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command.words())
                .redirectErrorStream(true)
                .redirectOutput(output.toFile());
        builder.environment().keySet().retainAll(INHERITED_VARIABLES);

        Process process = builder.start();
        try {
            process.getOutputStream().close();
            if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new CommandFailedException(
                        "'%s' did not finish within %d ms".formatted(command, timeout.toMillis()));
            }
            return process.exitValue();
        } finally {
            process.destroyForcibly();
        }
    }
}
