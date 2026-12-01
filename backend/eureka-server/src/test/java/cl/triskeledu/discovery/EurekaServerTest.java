package cl.triskeledu.discovery;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"eureka.client.register-with-eureka=false", "eureka.client.fetch-registry=false",
        "eureka.server.wait-time-in-ms-when-sync-empty=0"})
class EurekaServerTest {
    @Autowired TestRestTemplate http;

    @Test void dashboardAndRegistryAreAvailable() {
        assertThat(http.getForEntity("/", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        var registry = http.exchange("/eureka/apps", HttpMethod.GET,
            new HttpEntity<Void>(headers), String.class);
        assertThat(registry.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(registry.getBody()).contains("applications");
    }
}
