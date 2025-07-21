package com.github.errebenito.codingchallenges;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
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

        assertEquals(58164, count, "Expected word count not found");
        assertTrue(parts[1].contains("test.txt"), "Expected file name not found");
    }

    @Test
    @DisplayName("Verifies that passing the character count flag and a file produces the correct output")
    void givenCharacterCountFlagAndFileArgumentsWhenProcessingFileThenShouldOutputCharacterCountAndFileName() {
        String filePath = getTestFilePath("test.txt");
        String[] arguments = {"-m", filePath};

        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(arguments);

        String output = result.format();
        
        String[] parts = output.trim().split("\\s+");
        int count = Integer.parseInt(parts[0]);

        assertEquals(339292, count, "Expected character count not found");
        assertTrue(parts[1].contains("test.txt"), "Expected file name not found");
    }

    @Test
    @DisplayName("Verifies that multibyte characters are parsed correctly")
    void givenCharacterCountFlagAndFileWithMultiByteCharactersArgumentsWhenProcessingFileThenShouldOutputCharacterCountAndFileName() {
        String filePath = getTestFilePath("test2.txt");
        String[] arguments = {"-m", filePath};

        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(arguments);

        String output = result.format();
        
        String[] parts = output.trim().split("\\s+");
        int count = Integer.parseInt(parts[0]);

        
        assertEquals(36, count, "Expected character count not found");
        assertTrue(parts[1].contains("test2.txt"), "Expected file name not found");
    }

    @Test
    @DisplayName("Verifies that passing only a file produces the correct output")
    void givenOnlyFileArgumentsWhenProcessingFileThenShouldOutputLineWordAndByteCountsAndFileName() {
        String filePath = getTestFilePath("test.txt");
        String[] arguments = {filePath};

        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(arguments);

        String output = result.format();
        
        String[] parts = output.trim().split("\\s+");
        int lineCount = Integer.parseInt(parts[0]);
        int wordCount = Integer.parseInt(parts[1]);
        int byteCount = Integer.parseInt(parts[2]);


        assertEquals(7145, lineCount, "Expected line count not found");
        assertEquals(58164, wordCount, "Expected word count not found");
        assertEquals(342190, byteCount, "Expected word count not found");
        assertTrue(parts[3].contains("test.txt"), "Expected file name not found");
    }

    @Test
    @DisplayName("Verifies that passing an invalid flag and a file produces the correct output")
    void givenInvalidFlagAndFileArgumentsWhenProcessingFileThenShouldOutputLineWordAndByteCountsAndFileName() {
        String filePath = getTestFilePath("test.txt");
        String[] arguments = {"-p", filePath};

        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(arguments);

        String output = result.format();
        
        String[] parts = output.trim().split("\\s+");
        int lineCount = Integer.parseInt(parts[0]);
        int wordCount = Integer.parseInt(parts[1]);
        int byteCount = Integer.parseInt(parts[2]);


        assertEquals(7145, lineCount, "Expected line count not found");
        assertEquals(58164, wordCount, "Expected word count not found");
        assertEquals(342190, byteCount, "Expected word count not found");
        assertTrue(parts[3].contains("test.txt"), "Expected file name not found");
    }

    @Test
    @DisplayName("Passing -w flag and -m file should only output word count and not character count")
    void givenWordFlagAndDashMFileThenShouldNotIncludeCharacterCount() throws IOException {
         File file = new File("-m");
        Files.writeString(file.toPath(), "hello world again");

        try {
            String[] arguments = {"-w", "-m"};
            CCWc ccwc = new CCWc();
            FileCountResult result = ccwc.run(arguments);

            String output = result.format();
            String[] parts = output.trim().split("\\s+");

        
            assertEquals(2, parts.length, "Expected one counter output and filename");
            assertEquals(3, Integer.parseInt(parts[0]), "Expected word count of 3");
            assertEquals("-m", parts[1], "Expected file name to be -m");

        } finally {
            file.delete(); 
        }
    }
}
