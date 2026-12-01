package cl.triskeledu.gateway;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"eureka.client.enabled=false"})
class GatewayRoutingTest {
    static final HttpServer backend = startBackend();
    @LocalServerPort int port;

    static HttpServer startBackend() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                String body = exchange.getRequestURI().getPath() + "|" +
                    exchange.getRequestHeaders().getFirst("Authorization") + "|" +
                    exchange.getRequestHeaders().getFirst("X-Internal-Key");
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, bytes.length);
                try (var out = exchange.getResponseBody()) { out.write(bytes); }
            });
            server.start();
            return server;
        } catch (IOException e) { throw new IllegalStateException(e); }
    }

    @DynamicPropertySource
    static void services(DynamicPropertyRegistry registry) {
        for (String service : new String[]{"retos","selfies","progreso"}) {
            registry.add("spring.cloud.discovery.client.simple.instances.aprendo-ia-" + service + "[0].uri",
                () -> "http://127.0.0.1:" + backend.getAddress().getPort());
        }
    }

    WebTestClient http() {
        return WebTestClient.bindToServer().baseUrl("http://127.0.0.1:" + port).build();
    }

    @Test void routesPreservePathAndAuthorizationButRemoveInternalKey() {
        for (String path : new String[]{"/api/retos", "/api/selfies/x/foto", "/api/progreso"}) {
            http().get().uri(path).header("Authorization", "Bearer test")
                .header("X-Internal-Key", "not-forwarded").exchange().expectStatus().isOk()
                .expectBody(String.class).isEqualTo(path + "|Bearer test|null");
        }
    }

    @Test void healthRewriteAndNoInternalRoute() {
        http().get().uri("/api/salud/selfies").exchange().expectStatus().isOk()
            .expectBody(String.class).isEqualTo("/api/salud|null|null");
        http().get().uri("/api/salud").exchange().expectStatus().isOk()
            .expectBody().jsonPath("$.estado").isEqualTo("ok");
        http().get().uri("/internal/qr/owner/1").exchange().expectStatus().isNotFound();
        http().post().uri("/internal/selfies").exchange().expectStatus().isNotFound();
    }

    @AfterAll static void stopBackend() { backend.stop(0); }
}
