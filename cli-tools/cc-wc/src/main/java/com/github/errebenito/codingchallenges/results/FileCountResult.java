package com.github.errebenito.codingchallenges.results;

import java.io.File;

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
        if (options.hasOption("-l")) {
            sb.append(options.getOptionCounter("-l").getCount());
            sb.append(" ");
        }
        if (options.hasOption("-w")) {
            sb.append(options.getOptionCounter("-w").getCount());
            sb.append(" ");
        }
        if (options.hasOption("-c")) {
            sb.append(options.getOptionCounter("-c").getCount());
            sb.append(" ");
        }
        if (options.hasOption("-m")) {
            sb.append(options.getOptionCounter("-m").getCount());
            sb.append(" ");
        }
        sb.append(file.getPath());
        return sb.toString();
    }
}
