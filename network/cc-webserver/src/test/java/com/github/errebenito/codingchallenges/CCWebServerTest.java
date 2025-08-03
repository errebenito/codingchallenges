package com.github.errebenito.codingchallenges;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CCWebServerTest {

    @Test
    void testWebServerRespondsWithRequestedPath() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                new CCWebServer().start();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });

        Thread.sleep(200);

        try (Socket socket = new Socket("localhost", 8080);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("GET / HTTP/1.1");
            writer.println("Host: localhost");
            writer.println("User-Agent: MutationTester/1.0");
            writer.println("Connection: close");
            writer.println(); 

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }

            assertTrue(response.toString().contains("My web server served this page!"), 
                "Expected response to contain the requested HTML");
            assertTrue(response.toString().contains("HTTP/1.1 200 OK"), 
                "Expected response to contain the response headers");   
            assertTrue(response.toString().contains("Content-Type: text/html; charset=utf-8"), 
                "Expected response to contain the response headers");
                assertTrue(response.toString().contains("User-Agent: MutationTester/1.0"), 
                "Expected response to contain the response headers");
            assertTrue(response.toString().contains("Content-Length: "), 
                "Expected response to contain the response headers"); 
            assertTrue(response.toString().contains("Connection: close"), 
                "Expected response to contain the response headers");    
            assertTrue(response.toString().contains(""), 
                "Expected response to contain the response headers");                      

        } finally {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void testRequestLineWithExactlyTwoPartsIsRejectedAsBadRequest() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                new CCWebServer().start();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });

        Thread.sleep(200);

        try (Socket socket = new Socket("localhost", 8080);
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("GET /exactly-two");  
            writer.println(); 

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }

            assertTrue(response.toString().contains("400 Bad Request"),
                "Expected server to respond with 400 Bad Request for malformed request line");

        } finally {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void testResponseHeadersAreSeparatedFromBodyByBlankLine() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                new CCWebServer().start();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });

        Thread.sleep(200);

        try (Socket socket = new Socket("localhost", 8080);
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("GET / HTTP/1.1");
            writer.println("Host: localhost");
            writer.println("User-Agent: CustomClient/1.0");
            writer.println("Accept: */*");            
            writer.println("Connection: close");
            writer.println(); 

            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }

            int blankLineIndex = lines.indexOf("");
            assertTrue(blankLineIndex > 0, "Expected a blank line separating headers and body");

            String body = String.join("\n", lines.subList(blankLineIndex + 1, lines.size()));
            assertTrue(body.contains("My web server served this page!"),
                "Expected body to contain the response message");

        } finally {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void testMainMethodStartsServer() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                CCWebServer.main(new String[0]);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });

        Thread.sleep(200);

        try (Socket socket = new Socket("localhost", 8080);
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("GET / HTTP/1.1");
            writer.println("Host: localhost");
            writer.println("Connection: close");
            writer.println();

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }

            assertTrue(response.toString().contains("My web server served this page!"),
                "Expected server started via main() to respond correctly");

        } finally {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void testEmptyRequestLineIsIgnored() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                new CCWebServer().start();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });

        Thread.sleep(200);

        try (Socket socket = new Socket("localhost", 8080);
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println(""); 
            writer.println();   

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }

            assertFalse(response.toString().contains("Requested path"),
                "Expected no response for empty request line");

        } finally {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void testRequestLineWithLessThanTwoPartsIsIgnored() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                new CCWebServer().start();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });

        Thread.sleep(200);

        try (Socket socket = new Socket("localhost", 8080);
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("ONLYONEPART"); 
            writer.println();              

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }

            assertFalse(response.toString().contains("Requested path"),
                "Expected no response for request line with less than two parts");

        } finally {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void testRequestNonExistentFileReturns404() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                new CCWebServer().start();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });

        Thread.sleep(200);

        try (Socket socket = new Socket("localhost", 8080);
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("GET /thisdoesnotexist.html HTTP/1.1");
            writer.println("Host: localhost");
            writer.println("Connection: close");
            writer.println();

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }

            String responseStr = response.toString();

            assertTrue(responseStr.contains("HTTP/1.1 404 Not Found"),
                "Expected response to contain HTTP 404 Not Found status");
            assertTrue(responseStr.contains("Not Found"),
                "Expected response body to contain 'Not Found' message");

        } finally {
            executor.shutdown();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }
}