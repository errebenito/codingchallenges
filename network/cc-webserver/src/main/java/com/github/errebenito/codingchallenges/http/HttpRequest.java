package com.github.errebenito.codingchallenges.http;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HttpRequest {
    public final String method;
    public final String path;
    public final String protocol;
    public final Map<String, String> headers;

    private HttpRequest(String method, String path, String protocol, Map<String, String> headers) {
        this.method = method;
        this.path = path;
        this.protocol = protocol;
        this.headers = headers;
    }

    public static HttpRequest fromLines(List<String> lines) throws IllegalArgumentException {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Empty request lines");
        }

        String requestLine = lines.get(0);
        String[] parts = requestLine.split(" ");
        if (parts.length < 3) {
            throw new IllegalArgumentException("Malformed request line");
        }

        String method = parts[0];
        String path = parts[1];
        String protocol = parts[2];

        Map<String, String> headers = new LinkedHashMap<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isEmpty()) break;
            int colonIndex = line.indexOf(":");
            if (colonIndex != -1) {
                String name = line.substring(0, colonIndex).trim();
                String value = line.substring(colonIndex + 1).trim();
                headers.put(name, value);
            }
        }

        return new HttpRequest(method, path, protocol, headers);
    }

    public Map<String, String> getHeaders() {
        return headers;
    }
}