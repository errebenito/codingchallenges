package com.github.errebenito.codingchallenges.arguments;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class FlagParser {
    private static final Set<String> VALID_FLAGS = Set.of("l", "w", "c", "m");

    public CliArguments parse(String[] args) {
        Set<String> flags = new HashSet<>();
        File inputFile = new File("-"); // default to stdin

        for (String arg : args) {
            if (arg.equals("-")) {
                inputFile = new File("-");
                break;
            }

            if (arg.startsWith("-")) {
                parseFlagArgument(arg, flags);
            } else {
                inputFile = new File(arg);
                break;
            }
        }

        if (flags.isEmpty()) {
            flags.addAll(Set.of("-l", "-w", "-c"));
        }

        return new CliArguments(flags, inputFile);
    }

    private void parseFlagArgument(String arg, Set<String> flags) {
        for (int i = 1; i < arg.length(); i++) {
            String option = String.valueOf(arg.charAt(i));
            if (!VALID_FLAGS.contains(option)) {
                System.out.println("ccwc: invalid option -- '" + option + "'");
            }
            flags.add("-" + option);
        }
    }
}
