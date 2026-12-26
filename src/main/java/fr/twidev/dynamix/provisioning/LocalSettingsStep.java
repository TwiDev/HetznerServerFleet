package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.cloudinit.CloudInit;
import fr.twidev.dynamix.command.linux.Sed;
import fr.twidev.dynamix.common.RemotePath;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Fills in the copied files with what is specific to the node. */
public final class LocalSettingsStep implements ProvisioningStep {

    /** Files holding {@linkplain Token tokens}. */
    private static final List<RemotePath> FILES_WITH_TOKENS = List.of(
            NodeLayout.CLOUDNET.resolve("config.json"),
            NodeLayout.CLOUDNET.resolve("modules/CloudNet-Database-MySQL/config.json"),
            NodeLayout.SETTINGS.resolve("redis.properties"),
            NodeLayout.SETTINGS.resolve("sql.properties"));

    /** Files that refer to the shared services by their real address. */
    private static final List<RemotePath> FILES_WITH_SERVICE_ADDRESS = List.of(NodeLayout.CLOUDNET.resolve(
            "local/templates/Global/server/plugins/SwiftLogin/backend_configuration.yml"));

    /** Texts standing for a value in the files of the volume. */
    private enum Token {

        NODE_ADDRESS("%dyna_ip%"),
        NODE_NAME("%dyna_node%"),
        NODE_MEMORY("%dyna_memory%"),
        MASTER_ADDRESS("%master_ip%");

        private final String text;

        Token(String text) {
            this.text = text;
        }

        private String valueIn(ProvisioningContext context) {
            return switch (this) {
                case NODE_ADDRESS -> context.link().node().toString();
                case NODE_NAME -> context.id().nodeName();
                case NODE_MEMORY -> String.valueOf(context.memory().megabytes());
                case MASTER_ADDRESS -> context.link().gateway().toString();
            };
        }
    }

    /** Creates the step. It has no state, and can be shared by several templates. */
    public LocalSettingsStep() {
    }

    @Override
    public String title() {
        return "Settings of this node";
    }

    @Override
    public void apply(ProvisioningContext context, CloudInit.Builder script) {
        Map<String, String> tokens = new LinkedHashMap<>();
        for (Token token : Token.values()) {
            tokens.put(token.text, token.valueIn(context));
        }
        script.run(Sed.replace(tokens, FILES_WITH_TOKENS))
                .run(Sed.replace(
                        Map.of(context.serviceIp().toString(), context.link().gateway().toString()),
                        FILES_WITH_SERVICE_ADDRESS));
    }
}
