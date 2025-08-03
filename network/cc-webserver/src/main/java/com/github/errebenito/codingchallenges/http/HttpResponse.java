package com.github.errebenito.codingchallenges.http;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
    private final String statusLine;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private final StringBuilder body;

    public HttpResponse(String statusLine, StringBuilder body) {
        this.statusLine = statusLine;
        this.body = body;
        headers.put("Content-Length", String.valueOf(body.toString().getBytes(StandardCharsets.UTF_8).length));
        headers.put("Content-Type", "text/plain; charset=utf-8");
        headers.put("Connection", "close");
    }

    public void setHeader(String name, String value) {
        headers.put(name, value);
    }

    public void writeTo(PrintWriter out) {
        out.println(statusLine);
        headers.forEach((k, v) -> out.println(k + ": " + v));
        out.println(); 
        out.println(body);
    }
}
