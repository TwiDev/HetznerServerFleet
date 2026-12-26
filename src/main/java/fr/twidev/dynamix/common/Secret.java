package fr.twidev.dynamix.common;

/**
 * A value that must not be printed.
 *
 * <p>Its text form is masked, so a secret can be part of any record, log line or error message
 * without leaking. The real value has to be asked for explicitly.
 *
 * @param value the secret itself, in clear
 */
public record Secret(String value) {

    /** What is shown instead of a secret, and what is used in place of one in a preview. */
    public static final Secret MASKED = new Secret("********");

    /**
     * Returns the real value.
     *
     * @return the secret, in clear
     */
    public String reveal() {
        return value;
    }

    @Override
    public String toString() {
        return MASKED.value;
    }
}
