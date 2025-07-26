package com.github.errebenito.codingchallenges.counters;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class CompositeCounter implements Counter {

    private int byteCount = 0;
    private int characterCount = 0;
    private int wordCount = 0;
    private int lineCount = 0;

    @Override
    public void count(InputStream input) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int n;
        while ((n = input.read(buf)) != -1) {
            byteBuffer.write(buf, 0, n);
        }

        byte[] allBytes = byteBuffer.toByteArray();
        byteCount = allBytes.length;

        String content = new String(allBytes, StandardCharsets.UTF_8);
        characterCount = (int) content.codePoints().count();
        lineCount = (int) content.chars().filter(c -> c == '\n').count();

        String[] words = content.trim().isEmpty() ? new String[0] : content.trim().split("\\s+");
        wordCount = words.length;
    }

    @Override 
    public int getByteCount() { 
        return byteCount; 
    }
    
    @Override 
    public int getCharacterCount() { 
        return characterCount; 
    }
    
    @Override 
    public int getWordCount() { 
        return wordCount; 
    }
    
    @Override 
    public int getLineCount() { 
        return lineCount; 
    }
}

