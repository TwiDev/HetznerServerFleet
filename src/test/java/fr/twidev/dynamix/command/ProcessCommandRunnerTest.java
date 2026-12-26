package fr.twidev.dynamix.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProcessCommandRunnerTest {

    private final CommandRunner runner = new ProcessCommandRunner();

    @Test
    void capturesOutputAndExitCode() {
        CommandResult result = runner.run(Command.of("sh", "-c", "echo out; echo err >&2; exit 3"));

        assertEquals(3, result.exitCode());
        assertFalse(result.isSuccess());
        assertEquals("out\nerr", result.output());
    }

    @Test
    void doesNotInterpretArgumentsAsShellSyntax() {
        assertEquals("$(id); `id` && id", runner.run(Command.of("echo", "$(id); `id` && id")).output());
    }

    @Test
    void hidesTheEnvironmentOfDynamix() {
        List<String> allowed = List.of("PATH", "HOME", "USER", "LOGNAME", "LANG", "LC_ALL", "TERM", "SCREENDIR");

        String output = runner.run(Command.of("env")).output();

        List<String> names = Arrays.stream(output.split("\n")).map(line -> line.split("=")[0]).toList();
        assertTrue(allowed.containsAll(names), "leaked: " + names);
    }

    @Test
    void reportsMissingProgram() {
        assertThrows(CommandFailedException.class, () -> runner.run(Command.of("dynamix-no-such-program")));
    }

    @Test
    void reportsFailureOfMandatoryCommand() {
        CommandFailedException e = assertThrows(CommandFailedException.class,
                () -> runner.runOrThrow(Command.of("sh", "-c", "echo broken; exit 1")));

        assertTrue(e.getMessage().contains("broken"));
    }

    @Test
    @Timeout(10)
    void killsCommandThatHangs() {
        CommandRunner impatient = new ProcessCommandRunner(Duration.ofMillis(200));

        assertThrows(CommandFailedException.class, () -> impatient.run(Command.of("sleep", "30")));
    }
}
