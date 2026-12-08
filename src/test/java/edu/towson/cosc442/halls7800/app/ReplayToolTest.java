package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplayToolTest {
    @TempDir
    Path temp;

    @Test
    void replaysRecordAndCanPrintMapAndRecentMessages() throws Exception {
        Path recordFile = temp.resolve("run.txt");
        RunRecord record = new RunRecord(42L, Difficulty.UNDERGRADUATE, "Ada", List.of());
        Files.writeString(recordFile, record.toText(), StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        int result = ReplayTool.run(new String[]{
                recordFile.toString(), "--steps=1", "--map", "--log=3"
        }, new PrintStream(bytes, true, StandardCharsets.UTF_8));

        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(0, result);
        assertTrue(output.contains("The Halls of 7800 - replay"));
        assertTrue(output.contains("Adventurer: Ada"));
        assertTrue(output.contains("Actions replayed:"));
        assertTrue(output.contains("Last messages:"));
        assertTrue(output.contains("#"));
    }

    @Test
    void missingRecordWritesErrorAndReturnsOne() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int result = ReplayTool.run(
                new String[]{temp.resolve("missing.txt").toString()},
                new PrintStream(bytes, true, StandardCharsets.UTF_8));

        assertEquals(1, result);
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Could not read run record"));
    }

    @Test
    void malformedRecordWritesErrorAndReturnsOne() throws Exception {
        Path recordFile = temp.resolve("bad.txt");
        Files.writeString(recordFile, "not a record", StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        int result = ReplayTool.run(new String[]{recordFile.toString()},
                new PrintStream(bytes, true, StandardCharsets.UTF_8));

        assertEquals(1, result);
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Could not read run record"));
    }
}
