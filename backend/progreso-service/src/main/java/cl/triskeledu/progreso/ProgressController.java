package cl.triskeledu.progreso;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
@RestController public class ProgressController {
 private final Access access; private final ProgressService service;
 public ProgressController(Access access,ProgressService service){this.access=access;this.service=service;}
 public record Scan(@Positive long pointId,@NotBlank @Size(max=100) String code) {}
 public record Bonus(@Pattern(regexp="[a-f0-9]{64}") @NotBlank String owner,@Positive long pointId,@NotBlank @Pattern(regexp="[a-f0-9-]{36}") String evidenceId) {}
 @GetMapping("/api/progreso") public ProgressService.Summary get(@RequestHeader(value="Authorization",required=false) String auth){return service.summary(access.owner(auth));}
 @PostMapping("/api/progreso/qr") @ResponseStatus(HttpStatus.NO_CONTENT) public void qr(@RequestHeader(value="Authorization",required=false) String auth,@Valid @RequestBody Scan scan){service.qr(access.owner(auth),scan.pointId(),scan.code());}
 @PostMapping("/api/progreso/video") @ResponseStatus(HttpStatus.NO_CONTENT) public void video(@RequestHeader(value="Authorization",required=false) String auth,@Valid @RequestBody Scan scan){service.video(access.owner(auth),scan.pointId(),scan.code());}
 @GetMapping("/internal/qr/{owner}/{point}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eligible(@RequestHeader(value="X-Internal-Key",required=false) String key,@PathVariable String owner,@PathVariable long point){access.internal(key);service.requireQr(owner,point);}
 @PostMapping("/internal/selfies") @ResponseStatus(HttpStatus.NO_CONTENT) public void selfie(@RequestHeader(value="X-Internal-Key",required=false) String key,@Valid @RequestBody Bonus bonus){access.internal(key);service.selfie(bonus.owner(),bonus.pointId(),bonus.evidenceId());}
}
