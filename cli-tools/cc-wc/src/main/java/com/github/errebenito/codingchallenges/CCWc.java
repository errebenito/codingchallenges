package com.github.errebenito.codingchallenges;

import com.github.errebenito.codingchallenges.counters.CompositeCounter;
import com.github.errebenito.codingchallenges.results.FileCountResult;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashSet;
import java.util.Set;

public class CCWc {

    public FileCountResult run(String[] args) {
        Set<String> validFlags = Set.of("l", "w", "c", "m");
        Set<String> flags = new HashSet<>();
        File inputFile = new File("-"); 

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (!arg.startsWith("-")) {
                inputFile = new File(arg);
                break;
            }
            if (arg.equals("-")) {
                inputFile = new File(arg);
                break;
            }
            
            for (int j = 1; j < arg.length(); j++) {
                String option = String.valueOf(arg.charAt(j));
                if (!validFlags.contains(option)) {
                    System.out.println("ccwc: invalid option -- '" + option + "'");
                }
                flags.add("-" + option);
            }
        }

        if (flags.isEmpty()) {
            flags.addAll(Set.of("-l", "-w", "-c"));
        }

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