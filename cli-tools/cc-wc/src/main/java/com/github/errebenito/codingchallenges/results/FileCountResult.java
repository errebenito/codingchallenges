package com.github.errebenito.codingchallenges.results;

import java.io.File;

import com.github.errebenito.codingchallenges.counters.Counter;
import com.github.errebenito.codingchallenges.options.CountOptions;

public class FileCountResult {
    private final File file;
    private final CountOptions options;

    public FileCountResult(File file, CountOptions options) {
        this.file = file;
        this.options = options;
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        for (Counter counter : options.getCounters()) {
            sb.append(counter.getCount()).append(" ");
        }
        sb.append(file.getPath());
        return sb.toString();
    }
}
