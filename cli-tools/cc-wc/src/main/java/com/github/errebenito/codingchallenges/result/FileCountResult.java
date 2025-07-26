package com.github.errebenito.codingchallenges.results;

import java.io.File;
import java.util.Set;

import com.github.errebenito.codingchallenges.counters.CompositeCounter;

public class FileCountResult {
    private final File file;
    private final Set<String> flags;
    private final CompositeCounter counter;

    public FileCountResult(File file, Set<String> flags, CompositeCounter counter) {
        this.file = file;
        this.flags = flags;
        this.counter = counter;
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        if (flags.contains("-l")) sb.append(counter.getLineCount()).append(" ");
        if (flags.contains("-w")) sb.append(counter.getWordCount()).append(" ");
        if (flags.contains("-c")) sb.append(counter.getByteCount()).append(" ");
        if (flags.contains("-m")) sb.append(counter.getCharacterCount()).append(" ");
        sb.append(file.getPath());
        return sb.toString();
    }
}