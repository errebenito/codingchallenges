package com.github.errebenito.codingchallenges;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.github.errebenito.codingchallenges.results.FileCountResult;

class CCWcTest {
    private final CCWc ccwc = new CCWc();

    private String getTestFilePath(String filename) {
        URL resource = getClass().getClassLoader().getResource(filename);
        assertNotNull(resource, "Test resource not found: " + filename);
        return Paths.get(URI.create(resource.toString())).toString();
    }

    @ParameterizedTest
    @MethodSource("getFlagsAndCountsForFileArgument")
    @DisplayName("Verifies that the flags work")
    void givenFileAndCountArgumentsWhenCountingThenShouldOuputFilenameAndCorrectCount(String flag, String expectedCount) {
        String path = getTestFilePath("test.txt");
        
        FileCountResult result = ccwc.run(new String[]{flag, path});
        
        String[] parts = result.format().split(" ");
        assertEquals(expectedCount, parts[0]);
        assertTrue(parts[1].endsWith("test.txt"));
    }

    @ParameterizedTest
    @MethodSource("getFlagsAndCountsForFileArgument")
    @DisplayName("Verifies main method outputs correct count and filename")
    void givenFlagAndFileWhenMainRunsThenShouldPrintCorrectOutput(String flag, String expectedCount) {
        String path = getTestFilePath("test.txt");
        String[] args = new String[]{flag, path};
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent, true, StandardCharsets.UTF_8));

        try {
            CCWc.main(args);  
            String output = outContent.toString(StandardCharsets.UTF_8);
            String[] parts = output.trim().split("\\s+");

            assertEquals(expectedCount, parts[0]);
            assertTrue(parts[parts.length - 1].endsWith("test.txt"));
        } finally {
            System.setOut(originalOut); 
        }
    }

    private static Stream<Arguments> getFlagsAndCountsForFileArgument() {
        return Stream.of(
            Arguments.of("-c", "342190"),
            Arguments.of("-l", "7145"),
            Arguments.of("-w", "58164"),
            Arguments.of("-m", "339292")
      );
    }

    @Test
    @DisplayName("Verifies that if input cannot be read an exception is thrown")
    void givenNonExistentFileWhenParsingFileThenThrowsException() {
        String nonExistentPath = "this_file_does_not_exist.txt";
        String[] args = {"-l", nonExistentPath};

        UncheckedIOException ex = assertThrows(UncheckedIOException.class, () -> {
            ccwc.run(args);
        });

        assertTrue(ex.getCause() instanceof java.io.FileNotFoundException);
        assertTrue(ex.getMessage().contains("Failed to read input"));
    }

    @Test
    @DisplayName("Verifies that passing no flag arguments causes the default flags to be set") 
    void givenOnlyFilenameArgumentWhenCountingThenShouldOutputLineWordAndByteCountsFollowedByFilename(){
        String path = getTestFilePath("test.txt");
        
        FileCountResult result = ccwc.run(new String[]{path});
        
        String[] parts = result.format().split(" ");
        assertEquals("7145", parts[0]);
        assertEquals("58164", parts[1]);
        assertEquals("342190", parts[2]);
        assertTrue(parts[3].endsWith("test.txt"));
    }

    @Test
    @DisplayName("Verifies that when reading from standard input without any flag arguments, the default flags are used")
    void givenStdinAndNoFlagsWhenMainRunsThenShouldOutputLineWordAndByteCountsFollowedByFilename() throws Exception {
        String input = "word1 word2\nline2 😊\n";
        
        String output = captureMainOutput(new String[]{}, input);
        
        String[] parts = output.split(" ");
        assertEquals("2", parts[0]);
        assertEquals("4", parts[1]);
        assertEquals("23", parts[2]);
        assertEquals("-", parts[3]);   
    }
    
    @ParameterizedTest
    @MethodSource("getFlagsAndCountsForStandardInput")
    @DisplayName("Verifies that reading from standard input with a flag argument works")
    void givenStdinAndCountArgumentsWhenCountingThenShouldOuputFilenameAndCorrectCount(String flag, String expectedCount) throws Exception {
        String input = "word1 word2\nline2 😊\n";
        
        String output = captureMainOutput(new String[]{flag}, input);
        
        String[] parts = output.split(" ");
        assertEquals(expectedCount, parts[0]);
        assertEquals("-", parts[1]);   
    }

    private static Stream<Arguments> getFlagsAndCountsForStandardInput() {
        return Stream.of(
            Arguments.of("-c", "23"),
            Arguments.of("-l", "2"),
            Arguments.of("-w", "4"),
            Arguments.of("-m", "20")
      );
    }
    private String captureMainOutput(String[] args, String stdinInput) throws Exception {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;

        try (ByteArrayInputStream in = new ByteArrayInputStream(stdinInput.getBytes(StandardCharsets.UTF_8));
             ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
             PrintStream ps = new PrintStream(outBuffer)) {

            System.setIn(in);
            System.setOut(ps);
            
            CCWc.main(args);
            ps.flush();
            return outBuffer.toString().trim();

        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("Verifies that reading from an empty file outputs all counts as zero")
    void givenEmptyFileAndAllFlagsWhenCountingThenShouldOutputAllCountsAsZeroAndFilename() {
        String path = getTestFilePath("empty.txt");
        
        FileCountResult result = ccwc.run(new String[]{"-l", "-w", "-c", "-m", path});
        
        String[] parts = result.format().split(" ");
        assertEquals("0", parts[0]);
        assertEquals("0", parts[1]);
        assertEquals("0", parts[2]);
        assertEquals("0", parts[3]);
        assertTrue(parts[4].endsWith("empty.txt"));
    }

    @Test
    @DisplayName("Verifies that reading from a file that contains only whitespace outputs all counts as zero")
    void givenWhitespaceOnlyFileAndAllFlagsWhenCountingThenShouldOutputAllCountsAsZeroAndFilename() {
        String path = getTestFilePath("singlespace.txt");
        
        FileCountResult result = ccwc.run(new String[]{"-l", "-w", "-c", "-m", path});
        
        String[] parts = result.format().split(" ");
        assertEquals("0", parts[0]);
        assertEquals("0", parts[1]);
        assertEquals("1", parts[2]);
        assertEquals("1", parts[3]);
        assertTrue(parts[4].endsWith("singlespace.txt"));
    }

    @Test
    @DisplayName("Verifies that when reading from standard input with an invalid flag argument, it outputs a warning")
    void givenStdinAndInvalidFlagWhenMainRunsThenShouldOutputLineWordAndByteCountsFollowedByFilename() throws Exception {
        String input = "word1 word2\nline2 😊\n";
        
        String output = captureMainOutput(new String[]{"-z"}, input);
        
        assertTrue(output.contains("invalid option -- 'z'"));
    }

    @Test
    @DisplayName("Verifies that when reading from a file with an invalid flag argument, it outputs a warning")
    void givenFilenameAndInvalidFlagWhenMainRunsThenShouldOutputLineWordAndByteCountsFollowedByFilename() {
        String path = getTestFilePath("test.txt");
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent, true, StandardCharsets.UTF_8));
        
        try {
            ccwc.run(new String[]{"-z", path});
            String output = outContent.toString(StandardCharsets.UTF_8);
            assertTrue(output.contains("invalid option -- 'z'"));
        } finally {
            System.setOut(originalOut); 
        }
    }

    @Test
    @DisplayName("Verifies that when reading from standard input with an incomplete flag argument, it sets the default flags")
    void givenStdinAndIncompleteFlagWhenMainRunsThenShouldOutputLineWordAndByteCountsFollowedByFilename() throws Exception {
        String input = "word1 word2\nline2 😊\n";
        
        String output = captureMainOutput(new String[]{"-"}, input);
        
        String[] parts = output.split(" ");
        assertEquals("2", parts[0]);
        assertEquals("4", parts[1]);
        assertEquals("23", parts[2]);
        assertEquals("-", parts[3]); 
    }
}
