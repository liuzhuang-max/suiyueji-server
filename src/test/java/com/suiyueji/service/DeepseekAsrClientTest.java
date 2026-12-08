package com.suiyueji.service;

import com.suiyueji.common.BusinessException;
import com.suiyueji.config.AsrProperties;
import com.suiyueji.config.DeepseekProperties;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeepseekAsrClientTest {

    private static final byte[] AUDIO = {1, 2, 3, 4};

    private HttpServer server;
    private final AtomicReference<String> lastAuth = new AtomicReference<>();
    private final AtomicReference<String> lastBody = new AtomicReference<>();
    private volatile int status;
    private volatile String responseBody;

    @BeforeEach
    void startFakeServer() throws IOException {
        status = 200;
        responseBody = "{\"request_id\":\"r1\",\"text\":\"你好，世界\",\"duration_ms\":1200}";

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/tools/asr", exchange -> {
            lastAuth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            lastBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.ISO_8859_1));
            byte[] out = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, out.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(out);
            }
        });
        server.start();
    }

    @AfterEach
    void stopFakeServer() {
        server.stop(0);
    }

    private DeepseekAsrClient client(String apiKey, int port) {
        AsrProperties asr = new AsrProperties();
        asr.setDeepseekUrl("http://127.0.0.1:" + port + "/v1/tools/asr");
        DeepseekProperties deepseek = new DeepseekProperties();
        deepseek.setApiKey(apiKey);
        return new DeepseekAsrClient(asr, deepseek);
    }

    private DeepseekAsrClient client(String apiKey) {
        return client(apiKey, server.getAddress().getPort());
    }

    @Test
    void returnsTranscriptAndSendsKeyAndFile() {
        String text = client("test-key").transcribe(AUDIO);

        assertEquals("你好，世界", text);
        assertEquals("Bearer test-key", lastAuth.get());
        assertTrue(lastBody.get().contains("name=\"file\""));
        assertTrue(lastBody.get().contains("filename=\"speech.wav\""));
    }

    @Test
    void mapsDeepseekErrorsToFriendlyCodes() {
        Map<Integer, Integer> expected = Map.of(400, 1013, 413, 1014, 429, 1016, 503, 1016, 504, 1015, 500, 1017);
        for (Map.Entry<Integer, Integer> entry : expected.entrySet()) {
            status = entry.getKey();
            responseBody = "{\"error\":\"test\"}";
            BusinessException e = assertThrows(BusinessException.class,
                    () -> client("test-key").transcribe(AUDIO));
            assertEquals(entry.getValue().intValue(), e.getCode(), "HTTP " + entry.getKey());
        }
    }

    @Test
    void blankTranscriptIsRejected() {
        responseBody = "{\"request_id\":\"r2\",\"text\":\"   \",\"duration_ms\":500}";
        BusinessException e = assertThrows(BusinessException.class, () -> client("test-key").transcribe(AUDIO));
        assertEquals(1019, e.getCode());
    }

    @Test
    void missingKeyIsAConfigurationError() {
        assertThrows(IllegalStateException.class, () -> client("").transcribe(AUDIO));
        assertThrows(IllegalStateException.class, () -> client("YOUR_DEEPSEEK_API_KEY_HERE").transcribe(AUDIO));
    }

    @Test
    void unreachableServerGivesFriendlyError() throws IOException {
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0, 0, InetAddress.getByName("127.0.0.1"))) {
            closedPort = socket.getLocalPort();
        }
        BusinessException e = assertThrows(BusinessException.class,
                () -> client("test-key", closedPort).transcribe(AUDIO));
        assertEquals(1018, e.getCode());
    }
}