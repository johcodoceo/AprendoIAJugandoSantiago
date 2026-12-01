package cl.triskeledu.selfies;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class ProgressClientTest {
    private HttpServer server;
    private ProgressClient client;
    private final AtomicInteger status = new AtomicInteger(204);
    private final AtomicReference<String> received = new AtomicReference<>();
    private final AtomicReference<String> key = new AtomicReference<>();
    private final AtomicReference<String> body = new AtomicReference<>();
    @BeforeEach void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/", exchange -> {
            received.set(exchange.getRequestMethod()+" "+exchange.getRequestURI().getPath());
            key.set(exchange.getRequestHeaders().getFirst("X-Internal-Key"));
            body.set(new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(status.get(),-1); exchange.close();
        });
        server.start();
        client = new ProgressClient(RestClient.builder(),"http://127.0.0.1:"+server.getAddress().getPort(),"test-secret");
    }
    @AfterEach void stop() { server.stop(0); }
    @Test void sendsInternalKeyAndPayload() {
        client.requireQr("owner",1);
        assertEquals("GET /internal/qr/owner/1",received.get());
        assertEquals("test-secret",key.get());
        client.award("owner",1,"evidence");
        assertEquals("POST /internal/selfies",received.get());
        assertTrue(body.get().contains("evidence"));
        assertEquals("test-secret",key.get());
    }
    @Test void mapsConflictAndUnavailable() {
        status.set(409);
        assertEquals(409,assertThrows(ResponseStatusException.class,()->client.requireQr("owner",1)).getStatusCode().value());
        status.set(503);
        assertEquals(503,assertThrows(ResponseStatusException.class,()->client.requireQr("owner",1)).getStatusCode().value());
        assertEquals(503,assertThrows(ResponseStatusException.class,()->client.award("owner",1,"evidence")).getStatusCode().value());
    }
}
