package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListLimitTest {
    @TempDir
    Path directory;

    private String runList(Path file, String... args) throws Exception {
        String previousFile = System.getProperty("chronicle.file");
        PrintStream previousOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setProperty("chronicle.file", file.toString());
            System.setOut(captured);
            ChronicleCli.run(args);
            return output.toString(StandardCharsets.UTF_8);
        } finally {
            System.setOut(previousOut);
            if (previousFile == null) {
                System.clearProperty("chronicle.file");
            } else {
                System.setProperty("chronicle.file", previousFile);
            }
        }
    }

    @Test
    void printsLastTwoEntries() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая", "Вторая", "Третья"), StandardCharsets.UTF_8);

        String result = runList(file, "list", "--limit", "2");

        assertEquals(List.of("Вторая", "Третья"), result.lines().collect(java.util.stream.Collectors.toList()));
        assertEquals(List.of("Первая", "Вторая", "Третья"),
                Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    @Test
    void printsAllEntriesWhenLimitIsGreaterThanCount() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая", "Вторая"), StandardCharsets.UTF_8);

        String result = runList(file, "list", "--limit", "5");

        assertEquals(List.of("Первая", "Вторая"), result.lines().collect(java.util.stream.Collectors.toList()));
    }

    @Test
    void printsNothingForMissingJournal() throws Exception {
        Path file = directory.resolve("missing.txt");

        String result = runList(file, "list", "--limit", "2");

        assertEquals("", result);
        assertFalse(Files.exists(file));

    }

    @Test
    void printsAllEntriesWithoutLimit() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая", "Вторая"), StandardCharsets.UTF_8);

        String result = runList(file, "list");

        assertEquals(List.of("Первая", "Вторая"),
                result.lines().collect(java.util.stream.Collectors.toList()));
    }

    @Test
    void rejectsInvalidLimits() {
        Path file = directory.resolve("journal.txt");

        assertThrows(IllegalArgumentException.class,
                () -> runList(file, "list", "--limit"));
        assertThrows(IllegalArgumentException.class,
                () -> runList(file, "list", "--limit", "0"));
        assertThrows(IllegalArgumentException.class,
                () -> runList(file, "list", "--limit", "-1"));
        assertThrows(IllegalArgumentException.class,
                () -> runList(file, "list", "--limit", "abc"));
    }
}