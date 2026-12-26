package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.common.DynamixException;

import java.util.Arrays;

/**
 * Systems the provisioning steps are written for.
 */
public enum ServerImage {

    /** Debian 12, also known as Bookworm. */
    DEBIAN_12("debian-12", "bookworm");

    private final String imageName;
    private final String codename;

    ServerImage(String imageName, String codename) {
        this.imageName = imageName;
        this.codename = codename;
    }

    /**
     * Finds an image by its name at Hetzner.
     *
     * @param imageName name such as {@code debian-12}
     * @return the image
     * @throws DynamixException if the image is not supported
     */
    public static ServerImage parse(String imageName) {
        return Arrays.stream(values())
                .filter(image -> image.imageName.equals(imageName))
                .findFirst()
                .orElseThrow(() -> new DynamixException("'" + imageName + "' is not supported, use one of "
                        + Arrays.stream(values()).map(ServerImage::imageName).toList()));
    }

    /**
     * Name of the image at Hetzner.
     *
     * @return a name such as {@code debian-12}
     */
    public String imageName() {
        return imageName;
    }

    /**
     * Name of the release in package repositories.
     *
     * @return a name such as {@code bookworm}
     */
    public String codename() {
        return codename;
    }
}
