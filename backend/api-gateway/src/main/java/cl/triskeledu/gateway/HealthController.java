package cl.triskeledu.gateway;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/api/salud")
    public Map<String, String> health() {
        return Map.of("estado", "ok", "servicio", "api-gateway");
    }
}
