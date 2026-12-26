package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.cloudinit.CloudInit;

/**
 * Turns the steps of a template into the script a server runs on its first boot.
 */
public final class Provisioner {

    private Provisioner() {
    }

    /**
     * Runs the steps of a template, in order.
     *
     * @param context node to set up, with its template
     * @return the script of the first boot
     */
    public static CloudInit scriptFor(ProvisioningContext context) {
        CloudInit.Builder script = CloudInit.builder();
        for (ProvisioningStep step : context.template().steps()) {
            step.apply(context, script.section(step.title()));
        }
        return script.build();
    }
}
