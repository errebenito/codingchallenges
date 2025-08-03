package com.github.errebenito.codingchallenges;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import com.github.errebenito.codingchallenges.http.HttpRequest;
import com.github.errebenito.codingchallenges.http.HttpResponse;

public class CCWebServer {
    private ServerSocket serverSocket;
    private Socket clientSocket;
    private BufferedReader in;
    private PrintWriter out;

    private static final int DEFAULT_BACKLOG = 50;
    private static final int DEFAULT_PORT = 8080;
    
    public void start() throws IOException {
        InetAddress bindAddress = InetAddress.getLocalHost();
        serverSocket = new ServerSocket(DEFAULT_PORT, DEFAULT_BACKLOG, bindAddress);
        clientSocket = serverSocket.accept();

        in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        out = new PrintWriter(clientSocket.getOutputStream(), true);


        try {
            HttpRequest request = new HttpRequest(in);
            String requestedPath = request.path.equals("/") ? "/index.html" : request.path;

            File rootDir = new File("/www"); 
            File file = new File(rootDir, requestedPath);

        if (file.exists() && file.isFile() && file.canRead()) {
            String body = Files.readString(file.toPath(), StandardCharsets.UTF_8);

            HttpResponse response = new HttpResponse("HTTP/1.1 200 OK", body);
            
            response.setHeader("Content-Type", "text/html; charset=utf-8");
            
            String userAgent = request.getHeaders().get("User-Agent");
            if (userAgent != null) {
                response.setHeader("User-Agent", userAgent);
            }
            
            response.writeTo(out);
        } else {
            HttpResponse response = new HttpResponse("HTTP/1.1 404 Not Found", "Not Found");
            response.writeTo(out);
        }
    } catch (IOException e) {
        HttpResponse response = new HttpResponse("HTTP/1.1 400 Bad Request", "Malformed HTTP request");
        response.writeTo(out);
    }
        stop();
    }

    public void stop() throws IOException {
        serverSocket.close();
        clientSocket.close();
    }

    public static void main(String[] args) throws IOException {
        CCWebServer server = new CCWebServer();
        server.start();
    }
}
