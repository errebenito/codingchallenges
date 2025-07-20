package com.github.errebenito.codingchallenges;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Paths;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.github.errebenito.codingchallenges.results.FileCountResult;

class CCWcTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
    }

    private String getTestFilePath(String filename) {
        URL resource = getClass().getClassLoader().getResource(filename);
        assertNotNull(resource, filename + " not found");
        return Paths.get(URI.create(resource.toString())).toString();
    }

    @Test
    @DisplayName("Verifies that passing the byte count flag and a file produces the correct output")
    void givenByteCountFlagAndFileArgumentsWhenProcessingFileThenShouldOutputByteCountAndFileName() {
        String filePath = getTestFilePath("test.txt");
        String[] arguments = {"-c", filePath};

        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(arguments);

        String output = result.format();
        
        String[] parts = output.trim().split("\\s+");
        int count = Integer.parseInt(parts[0]);

        assertEquals(342190, count, "Expected byte count not found");
        assertTrue(parts[1].contains("test.txt"), "Expected file name not found");
    }

    @Test
    @DisplayName("Verifies that direct invocation works")
    void givenByteCountFlagAndFileArgumentsWhenCallingMainDirectlyThenShouldOutputByteCountAndFileName() {
        String filePath = getTestFilePath("test.txt");
        String[] arguments = {"-c", filePath};

        CCWc.main(arguments);

        String stdout = outContent.toString().trim();
        assertTrue(stdout.contains("342190"), "Expected byte count not found");
        assertTrue(stdout.contains("test.txt"), "Expected file name not found");
    }

    @Test
    @DisplayName("Verifies that not passing the byte count flag results in only the file name being output")
    void givenOnlyFileArgumentWhenProcessingFileThenShouldNotOutputByteCount() {
        String filePath = getTestFilePath("test.txt");
        String[] arguments = {filePath};

        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(arguments);

        String output = result.format().trim();

        assertFalse(output.matches("^\\d+\\s+.*"), "Output should not contain a byte count");
        assertTrue(output.endsWith("test.txt"), "File path should still appear in output");
    }

    @Test
    void givenOnlyByteCountFlagArgumentWhenProcessingFileThenShouldThrow() {
        String[] arguments = {"-c"};
        CCWc ccwc = new CCWc();

        assertThrows(RuntimeException.class, () -> ccwc.run(arguments),
                "Expected exception for missing file");
    }

    @Test
    @DisplayName("Verifies that passing the line count flag and a file produces the correct output")
    void givenLineCountFlagAndFileArgumentsWhenProcessingFileThenShouldOutputLineCountAndFileName() {
        String filePath = getTestFilePath("test.txt");
        String[] arguments = {"-l", filePath};

        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(arguments);

        String output = result.format();
        
        String[] parts = output.trim().split("\\s+");
        int count = Integer.parseInt(parts[0]);

        assertEquals(7145, count, "Expected line count not found");
        assertTrue(parts[1].contains("test.txt"), "Expected file name not found");
    }

    @Test
    @DisplayName("Verifies that passing the word count flag and a file produces the correct output")
    void givenWordCountFlagAndFileArgumentsWhenProcessingFileThenShouldOutputWordCountAndFileName() {
        String filePath = getTestFilePath("test.txt");
        String[] arguments = {"-w", filePath};

        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(arguments);

        String output = result.format();
        
        String[] parts = output.trim().split("\\s+");
        int count = Integer.parseInt(parts[0]);

        assertEquals(58164, count, "Expected line count not found");
        assertTrue(parts[1].contains("test.txt"), "Expected file name not found");
    }
}
