package com.github.errebenito.codingchallenges.counters;

import java.io.IOException;
import java.io.InputStream;

public class LineCounter implements Counter {
    private int lineCount = 0;
    private static final int NEW_LINE_CHARACTER = 10;

    @Override
    public void count(InputStream input) throws IOException {
        int currentByte;
        while ((currentByte = input.read()) != -1) {
            if (isNewLineCharacter(currentByte)) {
                lineCount++;
            }
        }
    }

    @Override
    public int getCount() {
        return lineCount;
    }

    private boolean isNewLineCharacter(final int currentByte) {
        return currentByte == NEW_LINE_CHARACTER;
    }
}
