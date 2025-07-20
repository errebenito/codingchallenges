package com.github.errebenito.codingchallenges.counters;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class WordCounter implements Counter {
    private int wordCount = 0;
    
    @Override
    public void count(InputStream input) throws IOException {
        wordCount = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] words = line.trim().split("\\s+");
                if (words.length == 1 && words[0].isEmpty()) {
                    continue;
                }
                wordCount += words.length;
            }  
        }
    }

    @Override
    public int getCount() {
        return wordCount;
    }
}
