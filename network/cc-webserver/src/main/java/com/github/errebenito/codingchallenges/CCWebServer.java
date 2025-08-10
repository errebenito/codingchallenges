package com.github.errebenito.codingchallenges;

import com.github.errebenito.codingchallenges.http.HttpRequest;
import com.github.errebenito.codingchallenges.http.HttpResponse;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CountDownLatch;

public class CCWebServer {
    private static final Charset CHARSET = StandardCharsets.UTF_8;

    private ServerSocketChannel serverSocketChannel;
    private Selector selector;
    private volatile boolean running = false;
    private volatile Throwable startupError;
    private final CountDownLatch startedLatch = new CountDownLatch(1);

    @SuppressWarnings("unused")
    private final int port;

    static class IOBuffers {
        ByteBuffer readBuffer = ByteBuffer.allocate(8192);
        Queue<ByteBuffer> writeQueue = new LinkedList<>();
        StringBuilder requestBuilder = new StringBuilder();
    }

    private final Map<SocketChannel, IOBuffers> clientBuffers = new HashMap<>();

    private final File rootDir = new File("/www");

    public CCWebServer() {
        this(8080);
    }

    public CCWebServer(int port) {
       this.port = port;
    }

    public int getPort() {
        if (serverSocketChannel != null && serverSocketChannel.socket().isBound()) {
            return serverSocketChannel.socket().getLocalPort();
        }
        return -1;
    }

    public void start() throws IOException {
        try {

            selector = Selector.open();
            
            serverSocketChannel = ServerSocketChannel.open();
            serverSocketChannel.socket().setReuseAddress(true);
            serverSocketChannel.configureBlocking(false);
            serverSocketChannel.bind(new InetSocketAddress(port));
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

            running = true;

            startedLatch.countDown();
            
            while (running) {
                selector.select();

                Iterator<SelectionKey> keys = selector.selectedKeys().iterator();

                while (keys.hasNext()) {
                    SelectionKey key = keys.next();
                    keys.remove();

                    if (!key.isValid()) continue;

                    if (key.isAcceptable()) {
                        accept(key);
                    } else if (key.isReadable()) {
                        read(key);
                    } else if (key.isWritable()) {
                        write(key);
                    }
                }
            }
        } catch (Throwable t) {
            startupError = t;
            startedLatch.countDown(); 
        } finally {
            closeAllClients();
            if (serverSocketChannel != null && serverSocketChannel.isOpen()) {
                try { serverSocketChannel.close(); } catch (IOException ignored) {}
            }
            if (selector != null && selector.isOpen()) {
                try { selector.close(); } catch (IOException ignored) {}
            }
        }    
    }

    public void stop() throws IOException, InterruptedException {
        running = false;
        if (selector != null) {
            selector.wakeup(); 
        }
    }

    public void awaitStarted() throws InterruptedException {
        startedLatch.await();
        if (startupError != null) {
            throw new IllegalStateException("Server failed to start", startupError);
        }
    }

    private void closeAllClients() {
        for (SocketChannel clientChannel : clientBuffers.keySet()) {
            try {
                clientChannel.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        clientBuffers.clear();
    }

    private void accept(SelectionKey key) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel clientChannel = serverChannel.accept();

        clientChannel.configureBlocking(false);
        clientChannel.register(selector, SelectionKey.OP_READ);
        System.out.println("Accepted new client: " + clientChannel);
        clientBuffers.put(clientChannel, new IOBuffers());
    }

    private void read(SelectionKey key) {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        System.out.println("Reading from client: " + clientChannel);
        IOBuffers state = clientBuffers.get(clientChannel);

        try {
            int bytesRead = clientChannel.read(state.readBuffer);
            if (bytesRead == -1) {
                closeClient(clientChannel);
                return;
            }

            state.readBuffer.flip();
            state.requestBuilder.append(CHARSET.decode(state.readBuffer));
            state.readBuffer.compact();

            String requestData = state.requestBuilder.toString();

            if (requestData.contains("\r\n\r\n") || requestData.contains("\n\n")) {
                String headersPart = requestData.split("\r\n\r\n|\n\n", 2)[0];
                List<String> lines = Arrays.asList(headersPart.split("\\r?\\n"));

                try {
                    HttpRequest request = HttpRequest.fromLines(lines);

                    ByteBuffer responseBuffer = buildResponseBuffer(request);
                    state.writeQueue.add(responseBuffer);
                    System.out.println("Enqueued response to client: " + clientChannel + " size: " + state.writeQueue.size());
                    key.interestOps(SelectionKey.OP_WRITE);
                } catch (IllegalArgumentException e) {
                    ByteBuffer responseBuffer = buildErrorResponse("HTTP/1.1 400 Bad Request", "Malformed HTTP request");
                    state.writeQueue.add(responseBuffer);
                    System.out.println("Enqueued error response to client: " + clientChannel + " size: " + state.writeQueue.size());
                    key.interestOps(SelectionKey.OP_WRITE);
                }
                state.requestBuilder.setLength(0);
            }
            state.readBuffer.compact();

        } catch (IOException e) {
            e.printStackTrace();
            closeClient(clientChannel);
        }
    }

    private void write(SelectionKey key) {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        System.out.println("Writing to client: " + clientChannel);
        IOBuffers state = clientBuffers.get(clientChannel);

        try {
            if (state == null) {
                System.out.println("No state for client, cancelling key and closing: " + clientChannel);
                key.cancel();
                try { clientChannel.close(); } catch (IOException ignore) {}
                return;
            }

            while (!state.writeQueue.isEmpty()) {
                ByteBuffer buf = state.writeQueue.peek();
                clientChannel.write(buf);
                System.out.println("Wrote " + (buf.position()) + " bytes to client: " + clientChannel + " remaining: " + buf.remaining());
                if (buf.hasRemaining()) {
                    key.interestOps(SelectionKey.OP_WRITE);
                    return;
                }
                state.writeQueue.poll();
            }

            try {
                clientChannel.socket().shutdownOutput();
            } catch (IOException ignored) {}
            key.cancel();
            closeClient(clientChannel);

        } catch (IOException e) {
            e.printStackTrace();
            closeClient(clientChannel);
        }
    }

    private void closeClient(SocketChannel clientChannel) {
        try {
            clientBuffers.remove(clientChannel);
            clientChannel.close();
        } catch (IOException e) {
        }
    }
    
    private ByteBuffer buildResponseBuffer(HttpRequest request) throws IOException {
        String requestedPath = request.path.equals("/") ? "/index.html" : request.path;

        File file = new File(rootDir, requestedPath);

        HttpResponse response;

        if (file.exists() && file.isFile() && file.canRead()) {
            String body = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            response = new HttpResponse("HTTP/1.1 200 OK", body);
            response.setHeader("Content-Type", "text/html; charset=utf-8");
            String userAgent = request.getHeaders().get("User-Agent");
            if (userAgent != null) {
                response.setHeader("User-Agent", userAgent);
            }
        } else {
            response = new HttpResponse("HTTP/1.1 404 Not Found", "Not Found");
        }

        return response.toByteBuffer();
    }

    private ByteBuffer buildErrorResponse(String statusLine, String body) {
        HttpResponse response = new HttpResponse(statusLine, body);
        return response.toByteBuffer();
    }

    public static void main(String[] args) throws IOException {
        new CCWebServer(0).start();
    }
}