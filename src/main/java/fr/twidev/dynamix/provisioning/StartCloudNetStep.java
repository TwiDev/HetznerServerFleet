package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.cloudinit.CloudInit;
import fr.twidev.dynamix.cloudnet.CloudNetCommands;
import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.command.linux.Coreutils;
import fr.twidev.dynamix.command.linux.Java;
import fr.twidev.dynamix.command.linux.Screen;
import fr.twidev.dynamix.common.MemorySize;

import java.time.Duration;

/** Launches CloudNet, then the first service of the node. */
public final class StartCloudNetStep implements ProvisioningStep {

    private static final String SESSION = "CloudNet";
    private static final int FIRST_SERVICES = 1;

    /** CloudNet reads its console once it is loaded. */
    private static final Duration STARTUP_TIME = Duration.ofSeconds(8);

    /** CloudNet only supervises: the memory goes to the Minecraft servers it starts. */
    private static final MemorySize MIN_HEAP = MemorySize.ofMegabytes(256);
    private static final MemorySize MAX_HEAP = MemorySize.ofMegabytes(456);
    private static final Duration MAX_PAUSE = Duration.ofMillis(50);
    private static final Command LAUNCHER = Java.runJar("launcher.jar", MIN_HEAP, MAX_HEAP, MAX_PAUSE);

    /** Creates the step. It has no state, and can be shared by several templates. */
    public StartCloudNetStep() {
    }

    @Override
    public String title() {
        return "CloudNet";
    }

    @Override
    public void apply(ProvisioningContext context, CloudInit.Builder script) {
        String firstServices = CloudNetCommands.startServices(
                context.template().cloudNetTask(), FIRST_SERVICES, context.id().nodeName());

        script.packages(Java.PACKAGE, Screen.PACKAGE)
                .run(Screen.start(SESSION, NodeLayout.CLOUDNET, LAUNCHER))
                .run(Coreutils.sleep(STARTUP_TIME))
                .run(Screen.type(SESSION, firstServices));
    }
}
