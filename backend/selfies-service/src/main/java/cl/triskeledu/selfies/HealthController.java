package cl.triskeledu.selfies;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController public class HealthController { @GetMapping("/api/salud") public Map<String,String> health() { return Map.of("estado","ok","servicio","selfies"); } }
