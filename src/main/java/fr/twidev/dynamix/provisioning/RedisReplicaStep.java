package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.cloudinit.CloudInit;
import fr.twidev.dynamix.cloudinit.RemoteFile;
import fr.twidev.dynamix.command.linux.Apt;
import fr.twidev.dynamix.command.linux.Curl;
import fr.twidev.dynamix.command.linux.Sed;
import fr.twidev.dynamix.command.linux.Systemctl;
import fr.twidev.dynamix.common.RemotePath;
import fr.twidev.dynamix.network.Port;

import java.net.URI;

/** Installs Redis from its own repository, as a replica of the shared one. */
public final class RedisReplicaStep implements ProvisioningStep {

    private static final URI REPOSITORY = URI.create("https://packages.redis.io/deb");
    private static final URI REPOSITORY_KEY = URI.create("https://packages.redis.io/gpg");
    /** The extension tells apt that the key is in text form. */
    private static final RemotePath KEYRING = RemotePath.of("/usr/share/keyrings/redis.asc");
    private static final RemotePath SOURCES = RemotePath.of("/etc/apt/sources.list.d/redis.sources");

    private static final String PACKAGE = "redis";
    private static final String SERVICE = "redis-server";
    private static final String USER = "redis";
    private static final RemotePath DIRECTORY = RemotePath.of("/etc/redis");
    private static final RemotePath MAIN_SETTINGS = DIRECTORY.resolve("redis.conf");
    private static final RemotePath REPLICA_SETTINGS = DIRECTORY.resolve("replica.conf");

    /** Creates the step. It has no state, and can be shared by several templates. */
    public RedisReplicaStep() {
    }

    @Override
    public String title() {
        return "Redis replica";
    }

    @Override
    public void apply(ProvisioningContext context, CloudInit.Builder script) {
        script.packages(Curl.PACKAGE, Curl.CERTIFICATES_PACKAGE)
                .run(Curl.download(REPOSITORY_KEY, KEYRING))
                .install(repository(context))
                .run(Apt.update())
                .run(Apt.install(PACKAGE))
                .install(replicaSettings(context))
                .run(Sed.append("include " + REPLICA_SETTINGS, MAIN_SETTINGS))
                .run(Systemctl.enable(SERVICE))
                .run(Systemctl.restart(SERVICE));
    }

    private static RemoteFile repository(ProvisioningContext context) {
        return RemoteFile.readable(SOURCES, """
                Types: deb
                URIs: %s
                Suites: %s
                Components: main
                Signed-By: %s
                """.formatted(REPOSITORY, context.image().codename(), KEYRING));
    }

    private static RemoteFile replicaSettings(ProvisioningContext context) {
        String password = context.redisPassword().reveal();
        return RemoteFile.secret(REPLICA_SETTINGS, """
                replicaof %s %s
                masterauth %s
                requirepass %s
                """.formatted(context.link().gateway(), Port.REDIS, password, password), USER);
    }
}
