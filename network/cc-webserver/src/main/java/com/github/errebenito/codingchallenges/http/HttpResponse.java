package com.github.errebenito.codingchallenges.http;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
    private final String statusLine;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private final String body;

    public HttpResponse(String statusLine, String body) {
        this.statusLine = statusLine;
        this.body = body;
        headers.put("Content-Length", String.valueOf(body.getBytes(StandardCharsets.UTF_8).length));
        headers.put("Content-Type", "text/plain; charset=utf-8");
        headers.put("Connection", "close");
    }

    public void setHeader(String name, String value) {
        headers.put(name, value);
    }

    public ByteBuffer toByteBuffer() {
        StringBuilder sb = new StringBuilder();
        sb.append(statusLine).append("\r\n");
        headers.forEach((k, v) -> sb.append(k).append(": ").append(v).append("\r\n"));
        sb.append("\r\n");
        sb.append(body);
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ByteBuffer.wrap(bytes);
    }
}