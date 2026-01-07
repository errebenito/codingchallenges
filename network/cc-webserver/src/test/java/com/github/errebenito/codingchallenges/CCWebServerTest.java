package com.github.errebenito.codingchallenges;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CCWebServerTest {

    private Path tmpRoot;
    private CCWebServer server;
    private ExecutorService serverExec;
    private Future<?> serverFuture;
    private int port;
    private HttpClient client;

    @BeforeAll
    void startServer() throws Exception {
        tmpRoot = Files.createTempDirectory("www-root");
        Files.writeString(tmpRoot.resolve("index.html"), "<h1>Hello World</h1>", StandardCharsets.UTF_8);
        Files.writeString(tmpRoot.resolve("hello.txt"), "Hello text file", StandardCharsets.UTF_8);

        port = pickFreePort();
        server = new CCWebServer(port, tmpRoot.toFile());

        serverExec = Executors.newSingleThreadExecutor();
        serverFuture = serverExec.submit(() -> {
            try { server.start(); } catch (IOException e) { throw new RuntimeException(e); }
        });

        waitUntilListening("127.0.0.1", port, Duration.ofSeconds(3));

        client = HttpClient.newHttpClient();
    }

    @AfterAll
    void stopServer() throws Exception {
        if (server != null) server.stop();
        if (serverFuture != null) serverFuture.get(3, TimeUnit.SECONDS);
        if (serverExec != null) serverExec.shutdownNow();
        if (tmpRoot != null) try (var s = Files.walk(tmpRoot)) {
            s.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    private static int pickFreePort() throws IOException {
        try (ServerSocket ss = new ServerSocket(0)) {
            ss.setReuseAddress(true);
            return ss.getLocalPort();
        }
    }

    private static void waitUntilListening(String host, int port, Duration timeout) throws Exception {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress(host, port), 200);
                return;
            } catch (IOException ignored) {
                Thread.sleep(25);
            }
        }
        fail("Server did not start listening within " + timeout.toMillis() + "ms");
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(2))
                .GET()
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @Test
    void servesIndexHtmlOnSlash() throws Exception {
        HttpResponse<String> res = get("/");
        assertEquals(200, res.statusCode());
        assertTrue(res.body().contains("Hello World"), "Response should contain index.html content");
        assertEquals("text/html; charset=utf-8",
                res.headers().firstValue("content-type").orElse(""),
                "Content-Type must be HTML for '/'");
    }

    @Test
    void servesExistingFile() throws Exception {
        HttpResponse<String> res = get("/hello.txt");
        assertEquals(200, res.statusCode());
        assertEquals("Hello text file", res.body());
    }

    @Test
    void returnsNotFoundForMissingFile() throws Exception {
        HttpResponse<String> res = get("/missing.txt");
        assertEquals(404, res.statusCode());
        assertTrue(res.body().toLowerCase().contains("not"), "404 body should mention not found");
    }

    @Test
    void contentLengthMatchesBodyBytes() throws Exception {
        HttpResponse<String> res = get("/");
        int headerLen = Integer.parseInt(res.headers().firstValue("content-length").orElse("-1"));
        int actualLen = res.body().getBytes(StandardCharsets.UTF_8).length;
        assertEquals(actualLen, headerLen, "Content-Length must equal UTF-8 body byte length");
    }

    @Test
    void connectionIsClosedAfterResponse() throws Exception {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("127.0.0.1", port), 1000);
            s.setSoTimeout(2000);
            OutputStream out = s.getOutputStream();
            InputStream in = s.getInputStream();

            out.write(("GET / HTTP/1.1\r\nHost: localhost\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.flush();

            String resp = readAll(in);
            assertTrue(resp.startsWith("HTTP/1.1 200"), "Expected 200 response");

            s.setSoTimeout(200);
            int b = in.read();
            assertEquals(-1, b, "Server should close connection after response");
        }
    }

    @Test
    void handlesConcurrentRequests() throws Exception {
        int parallel = 12;
        ExecutorService exec = Executors.newFixedThreadPool(parallel);
        List<Callable<Integer>> calls = new ArrayList<>();
        for (int i = 0; i < parallel; i++) {
            final String path = (i % 2 == 0) ? "/" : "/hello.txt";
            calls.add(() -> get(path).statusCode());
        }
        List<Future<Integer>> results = exec.invokeAll(calls);
        exec.shutdown();

        for (Future<Integer> f : results) {
            assertEquals(200, f.get().intValue());
        }
    }

    @Test
    void malformedRequestReturns400() {
  
        assertThrows(IOException.class, () -> {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress("127.0.0.1", port), 1000);
                s.setSoTimeout(800);

                OutputStream out = s.getOutputStream();
                InputStream in = s.getInputStream();

                out.write("GARBAGE\r\n\r\n".getBytes(StandardCharsets.UTF_8));
                out.flush();

                String resp = readAll(in);
                assertTrue(resp.startsWith("HTTP/1.1 400"), "Expected 400 Bad Request");
            }
        });
    }

    private static String readAll(InputStream in) throws IOException {
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
}

