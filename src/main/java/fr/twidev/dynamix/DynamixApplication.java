package fr.twidev.dynamix;

import fr.twidev.dynamix.cli.CommandShell;
import fr.twidev.dynamix.cli.CreateCommand;
import fr.twidev.dynamix.cli.DeleteCommand;
import fr.twidev.dynamix.cli.ListCommand;
import fr.twidev.dynamix.cli.MachineTypesCommand;
import fr.twidev.dynamix.cli.PreviewCommand;
import fr.twidev.dynamix.common.DynamixException;
import fr.twidev.dynamix.config.DynamixConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/**
 * Entry point: reads the configuration, then gives the operator a shell on top of {@link Dynamix}.
 */
public final class DynamixApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(DynamixApplication.class);
    private static final String CONFIG_VARIABLE = "DYNAMIX_CONFIG";
    private static final String DEFAULT_CONFIG_FILE = "dynamix.properties";
    private static final int EXIT_INVALID_CONFIG = 1;

    private DynamixApplication() {
    }

    /**
     * Runs the shell until the operator leaves it.
     *
     * @param args ignored, the configuration comes from a file and from the environment
     * @throws IOException if the input of the operator cannot be read
     */
    public static void main(String[] args) throws IOException {
        DynamixConfig config;
        try {
            Path file = Path.of(System.getenv().getOrDefault(CONFIG_VARIABLE, DEFAULT_CONFIG_FILE));
            config = DynamixConfig.load(file, System.getenv());
        } catch (DynamixException e) {
            LOGGER.error("Invalid configuration: {}", e.getMessage());
            System.exit(EXIT_INVALID_CONFIG);
            return;
        }

        try (Dynamix dynamix = Dynamix.start(config)) {
            LOGGER.info("Dynamix is ready, templates: {}", config.templates().keySet());
            shellOf(dynamix).run();
        }
        LOGGER.info("Dynamix stopped");
    }

    private static CommandShell shellOf(Dynamix dynamix) {
        return new CommandShell(
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out,
                List.of(
                        new CreateCommand(dynamix.nodes()),
                        new PreviewCommand(dynamix.nodes()),
                        new DeleteCommand(dynamix.nodes()),
                        new ListCommand(dynamix.nodes()),
                        new MachineTypesCommand(dynamix.cloud())));
    }
}
