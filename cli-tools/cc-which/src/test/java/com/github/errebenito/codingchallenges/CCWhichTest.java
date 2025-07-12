package com.github.errebenito.codingchallenges;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CCWhichTest {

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
            () -> assertNotEquals(0, ccWhich.getPath().length, "The PATH environment variable was not read correctly"),
            () -> assertEquals(System.getenv("PATH"), String.join(":",ccWhich.getPath()), 
                    "The PATH environment variable was read but differs from its expected value")
        );
    }
}
