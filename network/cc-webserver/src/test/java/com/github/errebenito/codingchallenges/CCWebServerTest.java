package com.github.errebenito.codingchallenges;

import org.junit.jupiter.api.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class CCWebServerTest {

    private ExecutorService executor;
    private CCWebServer server;
    private int port = 0;

    @BeforeEach
    void startServer() throws Exception {
        server = new CCWebServer(port);
        executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                server.start();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        server.awaitStarted();
    }

    @AfterEach
    void stopServer() throws Exception {
        if (server != null) server.stop();
        if (executor != null) {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void testIndexServedOnRootRequest() throws Exception {
        String response = sendRequest("GET / HTTP/1.1\r\nHost: localhost\r\n\r\n");
        assertTrue(response.contains("200 OK"));
        assertTrue(response.contains("<h1>Test Web Page</h1>"));
    }

    @Test
    void testIndexServedOnIndexHtmlRequest() throws Exception {
        String response = sendRequest("GET /index.html HTTP/1.1\r\nHost: localhost\r\n\r\n");
        assertTrue(response.contains("200 OK"));
        assertTrue(response.contains("<p>My web server served this page!</p>"));
    }

    @Test
    void testFileNotFoundReturns404() throws Exception {
        String response = sendRequest("GET /nope.html HTTP/1.1\r\nHost: localhost\r\n\r\n");
        assertTrue(response.contains("404 Not Found"));
    }

    @Test
    void testMalformedRequestReturns400() throws Exception {
        String response = sendRequest("INVALID REQUEST\r\n\r\n");
        assertTrue(response.contains("400 Bad Request"));
    }

    @Test
    void testMultipleClientsCanConnect() throws Exception {
        Callable<String> client1 = () -> sendRequest("GET / HTTP/1.1\r\nHost: localhost\r\n\r\n");
        Callable<String> client2 = () -> sendRequest("GET /index.html HTTP/1.1\r\nHost: localhost\r\n\r\n");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<String>> results = pool.invokeAll(List.of(client1, client2));
        for (Future<String> future : results) {
            String response = future.get(1, TimeUnit.SECONDS);
            assertTrue(response.contains("200 OK"));
        }
        pool.shutdown();
    }

    @Test
    void testHandlesEmptyRequest() throws Exception {
        String response = sendRequest("\r\n\r\n");
        assertTrue(response.contains("400 Bad Request"));
    }

    @Test
    void testHandlesRequestWithOnlyHeadersNoRequestLine() throws Exception {
        String response = sendRequest("Host: localhost\r\nUser-Agent: test\r\n\r\n");
        assertTrue(response.contains("400 Bad Request"));
    }

    @Test
    void testValidRequestIncludesUserAgentHeaderInResponse() throws Exception {
        String response = sendRequest("GET /index.html HTTP/1.1\r\nHost: localhost\r\nUser-Agent: test-client\r\n\r\n");
        assertTrue(response.contains("User-Agent: test-client"));
    }

    @Test
    void testRequestWithoutUserAgentDoesNotAddHeader() throws Exception {
        String response = sendRequest("GET /index.html HTTP/1.1\r\nHost: localhost\r\n\r\n");
        assertFalse(response.contains("User-Agent:"));
    }

    @Test
    void testHandlesNewlineOnlySeparators() throws Exception {
        String request = "GET /index.html HTTP/1.1\nHost: localhost\n\n";
        String response = sendRequest(request);
        assertTrue(response.contains("200 OK"));
    }

    @Test
    void testReuseOfServerSocketPort() throws Exception {
        stopServer();
        startServer(); 
        String response = sendRequest("GET / HTTP/1.1\r\nHost: localhost\r\n\r\n");
        assertTrue(response.contains("200 OK"));
    }

    @Test
    void testServerStartCompletesSuccessfully() throws Exception {
        assertDoesNotThrow(() -> server.awaitStarted());
    }

    @Test
    void testServerHandlesMultipleSequentialClients() throws Exception {
        for (int i = 0; i < 5; i++) {
            String response = sendRequest("GET /index.html HTTP/1.1\r\nHost: localhost\r\n\r\n");
            assertTrue(response.contains("200 OK"));
        }
    }

    @Test
    void testShutdownBeforeStartIsSafe() throws Exception {
        CCWebServer s = new CCWebServer();
        assertDoesNotThrow(() -> s.stop());
    }

    @Test
    void testRequestWithExtraHeadersStillWorks() throws Exception {
        String response = sendRequest("""
            GET /index.html HTTP/1.1\r
            Host: localhost\r
            User-Agent: test\r
            X-Extra: value\r
            \r
            """);
        assertTrue(response.contains("200 OK"));
    }

    @Test
    void testResponseHeadersAreCorrect() throws Exception {
        String response = sendRequest("GET /index.html HTTP/1.1\r\nHost: localhost\r\n\r\n");
        assertTrue(response.contains("Content-Length:"));
        assertTrue(response.contains("Content-Type: text/html"));
        assertTrue(response.contains("Connection: close"));
    }

    @Test
    void testHandlesRequestWithoutProtocol() throws Exception {
        String response = sendRequest("GET /index.html\r\nHost: localhost\r\n\r\n");
        assertTrue(response.contains("400 Bad Request"));
    }

    @Test
    void testHandlesRequestWithoutMethod() throws Exception {
        String response = sendRequest("/index.html HTTP/1.1\r\nHost: localhost\r\n\r\n");
        assertTrue(response.contains("400 Bad Request"));
    }

    @Test
    void testConcurrentConnectionsDoNotInterfere() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        Callable<String> r = () -> sendRequest("GET /index.html HTTP/1.1\r\nHost: localhost\r\n\r\n");
        List<Future<String>> results = pool.invokeAll(List.of(r, r, r));
        for (Future<String> result : results) {
            assertTrue(result.get().contains("200 OK"));
        }
        pool.shutdown();
    }

    @Test
    void testMalformedHeadersDoNotCrashServer() throws Exception {
        String response = sendRequest("GET /index.html HTTP/1.1\r\nX:::::::bad\r\n\r\n");
        assertTrue(response.contains("200 OK")); 
    }

    private String sendRequest(String rawRequest) throws IOException {
        Socket socket = new Socket("localhost", server.getPort());
        OutputStream out = socket.getOutputStream();
        out.write(rawRequest.getBytes(StandardCharsets.UTF_8));
        out.flush();

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            response.append(line).append("\n");
        }
        socket.close();
        return response.toString();
    }
}