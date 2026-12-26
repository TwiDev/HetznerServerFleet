package fr.twidev.dynamix.cli;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A table printed as text, with columns as wide as their contents.
 */
final class Table {

    private static final String COLUMN_GAP = "   ";

    private final List<List<String>> rows = new ArrayList<>();

    /**
     * Starts a table.
     *
     * @param headers titles of the columns
     */
    Table(String... headers) {
        rows.add(List.of(headers));
    }

    /**
     * Adds a row.
     *
     * @param cells one value per column, printed as text
     */
    void add(Object... cells) {
        rows.add(Arrays.stream(cells).map(String::valueOf).toList());
    }

    /**
     * Prints the table, headers first.
     *
     * @param out where to print
     */
    void print(PrintStream out) {
        int[] widths = new int[rows.get(0).size()];
        for (List<String> row : rows) {
            for (int column = 0; column < widths.length; column++) {
                widths[column] = Math.max(widths[column], row.get(column).length());
            }
        }
        for (List<String> row : rows) {
            StringBuilder line = new StringBuilder();
            for (int column = 0; column < widths.length; column++) {
                String cell = row.get(column);
                line.append(cell).append(" ".repeat(widths[column] - cell.length())).append(COLUMN_GAP);
            }
            out.println(line.toString().stripTrailing());
        }
    }
}
