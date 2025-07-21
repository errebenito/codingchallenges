package com.github.errebenito.codingchallenges.counters;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

public class CharacterCounter implements Counter {
    private int characterCount = 0;

    @Override
    public void count(InputStream input) throws IOException {
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            int firstChar;
            while ((firstChar = reader.read()) != -1) {
                char ch = (char) firstChar;
                if (Character.isHighSurrogate(ch)) {
                    int lowChar = reader.read();
                    if (lowChar != -1 && Character.isLowSurrogate((char) lowChar)) {
                        characterCount++;
                    } else {
                        characterCount++;
                        if (lowChar != -1) {
                            characterCount++;
                        }
                    }
                } else {
                    characterCount++;
                }
            }
        }
    }

    @Override
    public int getCount() {
        return characterCount;
    }
}
