package cl.triskeledu.retos;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/retos")
public class RetoController {
    private final RetoService service;
    public RetoController(RetoService service) { this.service = service; }

    @GetMapping
    public List<Reto> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public Reto obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reto crear(@Valid @RequestBody RetoRequest request) { return service.crear(request); }

    @PutMapping("/{id}")
    public Reto actualizar(@PathVariable Long id, @Valid @RequestBody RetoRequest request) { return service.actualizar(id, request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
