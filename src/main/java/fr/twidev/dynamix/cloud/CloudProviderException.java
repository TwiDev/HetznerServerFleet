package fr.twidev.dynamix.cloud;

import fr.twidev.dynamix.common.DynamixException;

/**
 * A request to the cloud provider failed.
 */
public class CloudProviderException extends DynamixException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception for a request the provider refused or did not complete.
     *
     * @param message what was asked, and what happened
     */
    public CloudProviderException(String message) {
        super(message);
    }

    /**
     * Creates an exception caused by the client of the provider.
     *
     * @param message what was asked, and what happened
     * @param cause   error reported by the client
     */
    public CloudProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
