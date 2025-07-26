package com.github.errebenito.codingchallenges.arguments;

import java.io.File;
import java.util.Set;

public class CliArguments {
    private final Set<String> flags;
    private final File inputFile;

    public CliArguments(Set<String> flags, File inputFile) {
        this.flags = flags;
        this.inputFile = inputFile;
    }

    public Set<String> getFlags() {
        return flags;
    }

    public File getInputFile() {
        return inputFile;
    }
}
