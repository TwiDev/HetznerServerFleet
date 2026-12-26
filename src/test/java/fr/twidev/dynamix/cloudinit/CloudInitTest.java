package fr.twidev.dynamix.cloudinit;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.RemotePath;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CloudInitTest {

    @Test
    void keepsEveryWordAsItIs() {
        List<String> tricky = List.of("echo", "it's", "$(id)", "a: b", "# no comment", "true", "007", "~", "", "x\n");

        Map<String, Object> document = parse(CloudInit.builder().section("Test").run(new Command(tricky)).build());

        assertEquals(List.of(List.of("set", "-e"), tricky), document.get("runcmd"));
    }

    @Test
    void installsAFileWhenItsTurnComes() {
        CloudInit script = CloudInit.builder()
                .section("Test")
                .run(Command.of("before"))
                .install(RemoteFile.secret(RemotePath.of("/etc/app/key"), "line 1\nline 2: #x\n", "app"))
                .run(Command.of("after"))
                .build();

        assertEquals(List.of(
                "set -e",
                "before",
                "install -D --owner=app --group=app --mode=0600 /run/dynamix/0-key /etc/app/key",
                "after",
                "rm --recursive /run/dynamix"), script.commands().map(Command::toString).toList());
        assertEquals(List.of(Map.of(
                "path", "/run/dynamix/0-key",
                "owner", "root:root",
                "permissions", "0600",
                "content", "line 1\nline 2: #x\n")), parse(script).get("write_files"));
    }

    @Test
    void leavesOutWhatIsNotUsed() {
        Map<String, Object> document = parse(CloudInit.builder().build());

        assertFalse(document.containsKey("packages"));
        assertFalse(document.containsKey("write_files"));
        assertEquals(false, document.get("ssh_pwauth"));
    }

    @Test
    void requiresASection() {
        CloudInit.Builder script = CloudInit.builder();

        assertThrows(IllegalStateException.class, () -> script.run(Command.of("ls")));
    }

    @Test
    void neverPrintsTheContentOfAFile() {
        assertFalse(RemoteFile.readable(RemotePath.of("/a"), "s3cret").toString().contains("s3cret"));
    }

    private static Map<String, Object> parse(CloudInit script) {
        String text = script.render();
        assertTrue(text.startsWith("#cloud-config\n"));
        return new Yaml().load(text);
    }
}
