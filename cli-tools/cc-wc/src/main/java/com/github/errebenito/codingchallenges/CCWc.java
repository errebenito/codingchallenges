package com.github.errebenito.codingchallenges;

import com.github.errebenito.codingchallenges.counters.ByteCounter;
import com.github.errebenito.codingchallenges.counters.Counter;
import com.github.errebenito.codingchallenges.options.CountOptions;
import com.github.errebenito.codingchallenges.results.FileCountResult;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

public class CCWc {
    public FileCountResult run(String[] args) {
        CountOptions options = parseArguments(args);
        File file = new File(args[args.length - 1]);

        try (InputStream input = new FileInputStream(file)) {
            for (Counter counter : options.getCounters()) {
                counter.count(input);
                input.close();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file: " + file.getPath(), e);
        }
        return new FileCountResult(file, options);
    }

    private CountOptions parseArguments(String[] args) {
        CountOptions options = new CountOptions();
        for (String arg : args) {
            if ("-c".equals(arg)) {
                options.addCounter("-c", new ByteCounter());
            }
        }
        return options;
    }

    public static void main(String[] args) {
        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(args);
        System.out.println(result.format());
    }
}