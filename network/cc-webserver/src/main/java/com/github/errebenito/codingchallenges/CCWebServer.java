package com.github.errebenito.codingchallenges;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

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


        String request = in.readLine();
        if (request != null && !request.isEmpty()) {
            String[] parts = request.split(" ");
            if (parts.length >= 2) {
                String path = parts[1];
                String body = "Requested path: " + path;
            
                out.println("HTTP/1.1 200 OK");
                out.println("Content-Type: text/plain; charset=utf-8");
                out.println("Content-Length: " + body.getBytes().length);
                out.println("Connection: close");
                out.println();
                out.println(body);
            }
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
