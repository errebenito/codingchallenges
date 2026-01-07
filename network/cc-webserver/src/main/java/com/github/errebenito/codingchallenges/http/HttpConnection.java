package com.github.errebenito.codingchallenges.http;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;

public class HttpConnection {
        private final SocketChannel channel;
        private final ByteBuffer buffer = ByteBuffer.allocate(8192);
        private final StringBuilder requestBuilder = new StringBuilder();
        private final Queue<ByteBuffer> writeQueue = new LinkedList<>();

        public HttpConnection(SocketChannel channel) {
            this.channel = channel;
        }

        public boolean read() throws IOException {
            int read = channel.read(buffer);
            if (read == -1) return true;

            buffer.flip();
            requestBuilder.append(StandardCharsets.UTF_8.decode(buffer));
            buffer.clear();
            return false;
        }

        public Optional<HttpRequest> parseRequest() {
            String data = requestBuilder.toString();
            if (data.contains("\r\n\r\n") || data.contains("\n\n")) {
                List<String> lines = Arrays.asList(data.split("\r?\n"));
                requestBuilder.setLength(0);
                try {
                    return Optional.of(HttpRequest.fromLines(lines));
                } catch (IllegalArgumentException e) {
                    queueResponse(new HttpResponse("HTTP/1.1 400 Bad Request", "Malformed request"));
                }
            }
            return Optional.empty();
        }

        public void queueResponse(HttpResponse response) {
            writeQueue.add(response.toByteBuffer());
        }

        public boolean write() throws IOException {
            while (!writeQueue.isEmpty()) {
                ByteBuffer buf = writeQueue.peek();
                channel.write(buf);
                if (buf.hasRemaining()) return false;
                writeQueue.poll();
            }
            return true;
        }
    }