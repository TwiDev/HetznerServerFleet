package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.command.CommandRunner;
import fr.twidev.dynamix.command.ProcessCommandRunner;
import fr.twidev.dynamix.common.RemotePath;
import fr.twidev.dynamix.network.Ipv4Address;
import fr.twidev.dynamix.network.Ipv4Subnet;
import fr.twidev.dynamix.network.Port;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LinuxCommandsTest {

    private final CommandRunner runner = new ProcessCommandRunner();

    @TempDir
    private Path directory;

    @Test
    void writesFirewallRules() {
        assertEquals("ufw allow 22/tcp", Ufw.allowPort(Port.SSH, Ipv4Subnet.EVERYWHERE).toString());
        assertEquals("ufw allow from 198.51.100.0/24 to any port 22 proto tcp",
                Ufw.allowPort(Port.SSH, Ipv4Subnet.parse("198.51.100.0/24")).toString());
        assertEquals("ufw allow proto gre from 203.0.113.10",
                Ufw.allowTunnelFrom(Ipv4Address.parse("203.0.113.10")).toString());
        assertEquals("ufw default deny incoming",
                Ufw.setDefault(Ufw.Direction.INCOMING, Ufw.Policy.DENY).toString());
    }

    @Test
    void keepsTheStartedProgramApart() {
        Command command = Screen.start("CloudNet", RemotePath.of("/root/dyna"), Command.of("java", "-jar", "a b.jar"));

        assertEquals(List.of("env", "--chdir=/root/dyna", "screen", "-d", "-m", "-S", "CloudNet",
                "java", "-jar", "a b.jar"), command.words());
    }

    /** Runs the real sed: it only understands some characters once they are escaped. */
    @Test
    @EnabledOnOs(OS.LINUX)
    void replacesTextsLiterally() throws IOException {
        Path file = Files.writeString(directory.resolve("settings"), "ip=1.2.3.4 other=1a2b3c4 path=[x]*/y$\n");

        runner.runOrThrow(Sed.replace(
                Map.of("1.2.3.4", "a&b/c\\d", "[x]*/y$", "ok"), List.of(RemotePath.of(file.toString()))));

        assertEquals("ip=a&b/c\\d other=1a2b3c4 path=ok\n", Files.readString(file));
    }

    @Test
    @EnabledOnOs(OS.LINUX)
    void appendsALine() throws IOException {
        Path file = Files.writeString(directory.resolve("redis.conf"), "port 6379\n");

        runner.runOrThrow(Sed.append("include /etc/redis/replica.conf", RemotePath.of(file.toString())));

        assertEquals("port 6379\ninclude /etc/redis/replica.conf\n", Files.readString(file));
    }
}
