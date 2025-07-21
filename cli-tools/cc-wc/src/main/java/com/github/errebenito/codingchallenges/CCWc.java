package com.github.errebenito.codingchallenges;

import com.github.errebenito.codingchallenges.counters.ByteCounter;
import com.github.errebenito.codingchallenges.counters.CharacterCounter;
import com.github.errebenito.codingchallenges.counters.Counter;
import com.github.errebenito.codingchallenges.counters.LineCounter;
import com.github.errebenito.codingchallenges.counters.WordCounter;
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

        for (Counter counter : options.getCounters()) {
            try (InputStream input = new FileInputStream(file)) {
                counter.count(input);
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to read file: " + file.getPath(), e);
            }
        }

        return new FileCountResult(file, options);
    }

    private CountOptions parseArguments(String[] args) {
        CountOptions options = new CountOptions();

        if (args.length == 1) {
            options.addCounter("-c", new ByteCounter());
            options.addCounter("-w", new WordCounter());
            options.addCounter("-l", new LineCounter());
            return options;
        } 

        for (int i = 0; i < args.length - 1; i++) {
            String arg = args[i];
            switch (arg) {
                case "-l":
                    options.addCounter("-l", new LineCounter());
                    break;
                case "-w":
                    options.addCounter("-w", new WordCounter());
                    break;
                case "-c":
                    options.addCounter("-c", new ByteCounter());
                    break;
                case "-m":
                    options.addCounter("-m", new CharacterCounter());
                    break;
                default:
                    break;
            }
        }

        if (options.getCounters().isEmpty()) {
            options.addCounter("-c", new ByteCounter());
            options.addCounter("-w", new WordCounter());
            options.addCounter("-l", new LineCounter());
        }

        return options;
    }

    public static void main(String[] args) {
        CCWc ccwc = new CCWc();
        FileCountResult result = ccwc.run(args);
        System.out.println(result.format());
    }
}