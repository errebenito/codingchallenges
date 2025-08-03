package com.github.errebenito.codingchallenges;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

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
            StringBuilder body = new StringBuilder("Requested path: " + request.path);

            String userAgent = request.getHeaders().get("User-Agent");
            if (userAgent != null) {
                body.append("\nUser-Agent: ").append(userAgent);
            }

            HttpResponse response = new HttpResponse("HTTP/1.1 200 OK", body);
            response.writeTo(out);
        } catch (IOException e) {
            HttpResponse response = new HttpResponse("HTTP/1.1 400 Bad Request", new StringBuilder("Malformed HTTP request"));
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
