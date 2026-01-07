package com.github.errebenito.codingchallenges;

import com.github.errebenito.codingchallenges.http.HttpConnection;
import com.github.errebenito.codingchallenges.http.HttpRequest;
import com.github.errebenito.codingchallenges.http.HttpResponse;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CCWebServer {

    private final int port;
    private final File rootDir;
    private ServerSocketChannel serverChannel;
    private Selector selector;
    private volatile boolean running = false;

    Logger logger = LoggerFactory.getLogger(CCWebServer.class);

    public CCWebServer(int port, File rootDir) {
        this.port = port;
        this.rootDir = rootDir;
    }

    public void start() throws IOException {
        selector = Selector.open();
        serverChannel = ServerSocketChannel.open();
        serverChannel.configureBlocking(false);
        serverChannel.bind(new InetSocketAddress(port));
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);

        running = true;

        while (running) {
            selector.select();
            Iterator<SelectionKey> it = selector.selectedKeys().iterator();

            while (it.hasNext()) {
                SelectionKey key = it.next();
                it.remove();

                if (!key.isValid()) continue;

                try {
                    if (key.isAcceptable()) accept(key);
                    else if (key.isReadable()) read(key);
                    else if (key.isWritable()) write(key);
                } catch (IOException e) {
                    closeClient(key);
                }
            }
        }

        stopServer();
    }

    public void stop() throws IOException {
        running = false;
        selector.wakeup();
    }

    private void accept(SelectionKey key) throws IOException {
        ServerSocketChannel server = (ServerSocketChannel) key.channel();
        SocketChannel client = server.accept();
        client.configureBlocking(false);
        SelectionKey clientKey = client.register(selector, SelectionKey.OP_READ);
        clientKey.attach(new HttpConnection(client));
    }

    private void read(SelectionKey key) throws IOException {
        HttpConnection conn = (HttpConnection) key.attachment();
        boolean closed = conn.read();
        if (closed) {
            closeClient(key);
            return;
        }

        Optional<HttpRequest> requestOpt = conn.parseRequest();
        requestOpt.ifPresent(req -> {
            HttpResponse response = handleRequest(req);
            conn.queueResponse(response);
            key.interestOps(SelectionKey.OP_WRITE);
        });
    }

    private void write(SelectionKey key) throws IOException {
        HttpConnection conn = (HttpConnection) key.attachment();
        boolean done = conn.write();
        if (done) closeClient(key);
    }

    private HttpResponse handleRequest(HttpRequest request) {
        String path = request.path.equals("/") ? "/index.html" : request.path;
        File file = new File(rootDir, path);

        if (file.exists() && file.isFile() && file.canRead()) {
            try {
                String body = Files.readString(file.toPath(), StandardCharsets.UTF_8);
                HttpResponse res = new HttpResponse("HTTP/1.1 200 OK", body);
                res.setHeader("Content-Type", "text/html; charset=utf-8");
                return res;
            } catch (IOException e) {
                return new HttpResponse("HTTP/1.1 500 Internal Server Error", "Error reading file");
            }
        } else {
            return new HttpResponse("HTTP/1.1 404 Not Found", "File not found");
        }
    }

    private void closeClient(SelectionKey key) {
        try {
            key.cancel();
            SocketChannel sc = (SocketChannel) key.channel();
            sc.close();
        } catch (IOException e) {
            logger.error("Error closing client", e);
        }
    }

    private void stopServer() {
        try {
            for (SelectionKey key : selector.keys()) {
                Channel c = key.channel();
                if (c instanceof SocketChannel) c.close();
            }
            serverChannel.close();
            selector.close();
        } catch (IOException e) {
            logger.error("Error stopping server", e);
        }
    }

    public int getPort() {
        return serverChannel.socket().getLocalPort();
    }

    public static void main(String[] args) throws IOException {
        File root = new File("www");
        CCWebServer server = new CCWebServer(8080, root);
        server.start();
    }
}