package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.cloudinit.CloudInit;

import java.util.function.BiConsumer;

/**
 * One stage of the setup of a node. Steps are independent: a template picks the ones it wants, and can
 * bring its own.
 */
public interface ProvisioningStep {

    /**
     * What the step does, in a few words. Used as a title in the script.
     *
     * @return the title, on a single line
     */
    String title();

    /**
     * Adds the packages, files and commands of the step.
     *
     * @param context what is known about the node
     * @param script  script to complete, already in the section of this step
     */
    void apply(ProvisioningContext context, CloudInit.Builder script);

    /**
     * Creates a step from a function.
     *
     * @param title  title of the step
     * @param action what {@link #apply} does
     * @return the step
     */
    static ProvisioningStep of(String title, BiConsumer<ProvisioningContext, CloudInit.Builder> action) {
        return new ProvisioningStep() {
            @Override
            public String title() {
                return title;
            }

            @Override
            public void apply(ProvisioningContext context, CloudInit.Builder script) {
                action.accept(context, script);
            }
        };
    }
}
