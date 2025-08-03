package com.github.errebenito.codingchallenges.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpRequest {
    public final String method;
    public final String path;
    public final String protocol;
    public final Map<String, String> headers;

    public HttpRequest(BufferedReader in) throws IOException {
        String requestLine = in.readLine();
        if (requestLine == null || requestLine.isEmpty()) {
            throw new IOException("Empty request");
        }

        String[] parts = requestLine.split(" ");
        if (parts.length < 3) {
            throw new IOException("Malformed request line");
        }

        this.method = parts[0];
        this.path = parts[1];
        this.protocol = parts[2];
        this.headers = new LinkedHashMap<>();

        String line;
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            addHeaderIfPresent(line);
        }
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    private void addHeaderIfPresent(String line) {
        int colonIndex = line.indexOf(":");
        if (colonIndex != -1) {
            String name = line.substring(0, colonIndex).trim();
            String value = line.substring(colonIndex + 1).trim();
            headers.put(name, value);
        }
    }
}
