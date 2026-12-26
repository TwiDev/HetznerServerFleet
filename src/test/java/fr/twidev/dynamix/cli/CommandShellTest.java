package fr.twidev.dynamix.cli;

import fr.twidev.dynamix.common.DynamixException;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandShellTest {

    private final EchoCommand echo = new EchoCommand();

    @Test
    void splitsArgumentsAndIgnoresCase() throws IOException {
        run("  ECHO   one  two \nexit\n");

        assertEquals(List.of(List.of("one", "two")), echo.calls);
    }

    @Test
    void stopsAtTheEndOfTheInput() throws IOException {
        run("echo last");

        assertEquals(1, echo.calls.size());
    }

    @Test
    void doesNotMatchPrefixes() throws IOException {
        String output = run("echoes one\n");

        assertEquals(List.of(), echo.calls);
        assertTrue(output.contains("Unknown command 'echoes'"));
    }

    @Test
    void survivesFailingCommands() throws IOException {
        String output = run("echo\necho fail\necho crash\necho fine\n");

        assertTrue(output.contains("Usage: echo <words>"));
        assertTrue(output.contains("Error: expected failure"));
        assertTrue(output.contains("Unexpected error"));
        assertEquals(List.of("fine"), echo.calls.get(echo.calls.size() - 1));
    }

    @Test
    void helpListsEveryCommand() throws IOException {
        String output = run("help\n");

        assertTrue(output.contains("echo <words>"));
        assertTrue(output.contains("exit"));
    }

    private String run(String input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new CommandShell(
                new BufferedReader(new StringReader(input)),
                new PrintStream(output, true, StandardCharsets.UTF_8),
                List.of(echo)).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    private static final class EchoCommand implements ShellCommand {

        private final List<List<String>> calls = new ArrayList<>();

        @Override
        public String name() {
            return "echo";
        }

        @Override
        public String usage() {
            return "<words>";
        }

        @Override
        public String description() {
            return "Repeat";
        }

        @Override
        public void execute(List<String> arguments, PrintStream out) {
            if (arguments.isEmpty()) {
                throw new UsageException();
            }
            if (arguments.contains("fail")) {
                throw new DynamixException("expected failure");
            }
            if (arguments.contains("crash")) {
                throw new IllegalStateException("bug");
            }
            calls.add(arguments);
        }
    }
}
