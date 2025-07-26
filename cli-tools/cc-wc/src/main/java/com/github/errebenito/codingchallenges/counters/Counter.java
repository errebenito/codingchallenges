package com.github.errebenito.codingchallenges.counters;

import java.io.IOException;
import java.io.InputStream;

public interface Counter {
    void count(InputStream input) throws IOException;
    int getByteCount();
    int getCharacterCount();
    int getWordCount();
    int getLineCount();
}
