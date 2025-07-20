package com.github.errebenito.codingchallenges.counters;

import java.io.IOException;
import java.io.InputStream;

public class ByteCounter implements Counter {
    private int byteCount = 0;

    public void count(InputStream input) throws IOException {
        while ((input.read()) != -1) {
            byteCount++;
        }
    }

    public int getCount() {
        return byteCount;
    }
}
