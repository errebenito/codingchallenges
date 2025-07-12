package com.github.errebenito.codingchallenges;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class CCWhichTest {

    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;
    private ByteArrayOutputStream outContent;
    private ByteArrayOutputStream errContent;

    @BeforeEach
    void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        errContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    @DisplayName("Verifies that passing no arguments works")
    void givenCommandLineInvocationWithNoArgumentsWhenReadingArgumentsThenShouldNotStoreArguments() {
        CCWhich ccWhich = new CCWhich(); 
        
        ccWhich.run(new String[]{});          
        
        assertTrue(ccWhich.getCommands().isEmpty(), "Found unexpected commands");
    }

    @Test
    @DisplayName("Verifies that reading arguments from the command line works")
    void givenCommandLineInvocationWithArgumentsWhenReadingArgumentsThenShouldStoreArguments() {
        String[] arguments = {"go", "ls", "python3"};
        CCWhich ccWhich = new CCWhich(); 
        
        ccWhich.run(arguments);          

        assertAll("Verifying argument parsing and storage",
            () -> assertEquals(arguments.length, ccWhich.getCommands().size(), "Number of arguments does not match number of commands"),
            () -> assertTrue(ccWhich.getCommands().contains(arguments[0]), "Expected command not found: " + arguments[0]),
            () -> assertTrue(ccWhich.getCommands().contains(arguments[1]), "Expected command not found: " + arguments[1]),
            () -> assertTrue(ccWhich.getCommands().contains(arguments[2]), "Expected command not found: " + arguments[2])
        );
    }

    @Test
    @DisplayName("Verifies that reading the $PATH environment variableworks")
    void givenCommandLineInvocationWhenReadingPathThenShouldStorePathContents() {
        CCWhich ccWhich = new CCWhich(); 
        
        ccWhich.run(new String[]{}); 
        
        assertAll("Verifying reading of environment variables",
            () -> assertNotEquals(0, ccWhich.getPathContents().length, "The PATH environment variable was not read correctly"),
            () -> assertEquals(System.getenv("PATH"), String.join(":",ccWhich.getPathContents()), 
                    "The PATH environment variable was read but differs from its expected value")
        );
    }

    @Test
    @DisplayName("Verifies that direct invocation of the main() method works")
    void givenDirectInvocationWithArgumentsWhenReadingArgumentsThenShouldStoreArguments() {
        String[] arguments = {"go", "ls", "python3"};
        
        CCWhich.main(arguments);
        
        String stdout = outContent.toString().trim();
        String stderr = errContent.toString().trim();
        
        assertAll("Verifying that commands are found/not found as expected",
            () -> assertTrue(stdout.contains("/usr/bin/ls"), "Expected command not found"),
            () -> assertTrue(stdout.contains("/usr/bin/python3"), "Expected command not found"),
            () -> assertFalse(stdout.contains("go"), "Unexpected command found"),
            () -> assertTrue(stderr.contains("ccwhich: no go"), "Unexpected command found")
        );
    }

    @Test
    @DisplayName("Verifies that non-executable files are skipped")
    void givenNonExecutableFileWhenFindingCommandThenShouldNotReturnIt(@TempDir Path tempDir) throws IOException {
        File fakeCommand = tempDir.resolve("fakecmd").toFile();
        assertTrue(fakeCommand.createNewFile(), "Failed to create temp file");
        assertTrue(fakeCommand.setExecutable(false), "Failed to make file non-executable");

        CCWhich ccWhich = new CCWhich() {
            @Override
            public String[] getPathContents() {
                return new String[] { tempDir.toString() };
            }
        };

        ccWhich.run(new String[] { "fakecmd" });

        String stdout = outContent.toString().trim();
        String stderr = errContent.toString().trim();

        assertAll(
            () -> assertFalse(stdout.contains("fakecmd"), "Non-executable file should not be printed to stdout"),
            () -> assertTrue(stderr.contains("ccwhich: no fakecmd"), "Expected error message for fakecmd")
        );
    }

    @Test
    void givenDirectoryMarkedExecutableThenShouldNotBeIncluded(@TempDir Path tempDir) {
        File dir = tempDir.resolve("fakeDir").toFile();
        assertTrue(dir.mkdir(), "Directory creation failed");
        assertTrue(dir.setExecutable(true));

        CCWhich ccWhich = new CCWhich() {
            @Override
            public String[] getPathContents() {
                return new String[]{ tempDir.toString() };
            }
        };

        ccWhich.run(new String[]{"fakeDir"});

        String stdout = outContent.toString().trim();
        String stderr = errContent.toString().trim();

        assertFalse(stdout.contains("fakeDir"));
        assertTrue(stderr.contains("ccwhich: no fakeDir"));
    }
}
