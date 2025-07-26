package com.github.errebenito.codingchallenges;

import com.github.errebenito.codingchallenges.arguments.CliArguments;
import com.github.errebenito.codingchallenges.arguments.FlagParser;
import com.github.errebenito.codingchallenges.counter.CompositeCounter;
import com.github.errebenito.codingchallenges.result.FileCountResult;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Set;

public class CCWc {
    private final FlagParser parser = new FlagParser();

    public FileCountResult run(String[] args) {
        CliArguments cliArguments = parser.parse(args);
        Set<String> flags = cliArguments.getFlags();
        File inputFile = cliArguments.getInputFile();

        CompositeCounter counter = new CompositeCounter();
        try (InputStream input = inputFile.getPath().equals("-")
                ? System.in
                : new FileInputStream(inputFile)) {
            counter.count(input);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read input", e);
        }

        return new FileCountResult(inputFile, flags, counter);
    }

    public static void main(String[] args) {
        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(args);
        System.out.println(result.format());
    }
}