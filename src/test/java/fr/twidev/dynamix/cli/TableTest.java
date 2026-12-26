package fr.twidev.dynamix.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TableTest {

    @Test
    void alignsColumnsOnTheWidestCell() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Table table = new Table("ID", "NAME");
        table.add(2, "a");
        table.add(1234, "b");

        table.print(new PrintStream(output, true, StandardCharsets.UTF_8));

        assertEquals(List.of("ID     NAME", "2      a", "1234   b"),
                output.toString(StandardCharsets.UTF_8).lines().toList());
    }
}
