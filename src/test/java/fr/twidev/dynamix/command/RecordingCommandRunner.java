package fr.twidev.dynamix.command;

import java.util.ArrayList;
import java.util.List;

/** Records the commands instead of running them. */
public final class RecordingCommandRunner implements CommandRunner {

    private final List<String> commands = new ArrayList<>();
    private String failing;

    @Override
    public CommandResult run(Command command) {
        commands.add(command.toString());
        boolean fails = failing != null && command.toString().contains(failing);
        return new CommandResult(fails ? 1 : 0, fails ? "failure" : "");
    }

    /** Makes every command containing the given text exit with an error. */
    public void failOn(String text) {
        failing = text;
    }

    public List<String> commands() {
        return List.copyOf(commands);
    }

    public String lastCommand() {
        return commands.get(commands.size() - 1);
    }

    public void clear() {
        commands.clear();
    }
}
