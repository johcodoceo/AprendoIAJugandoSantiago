package cl.triskeledu.retos;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class RetoService {
    private final RetoRepository repository;
    public RetoService(RetoRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Reto> listar() { return repository.findAll(org.springframework.data.domain.Sort.by("id")); }

    @Transactional(readOnly = true)
    public Reto obtener(Long id) { return buscar(id); }

    @Transactional
    public Reto crear(RetoRequest request) {
        return repository.save(new Reto(request.titulo().trim(), request.descripcion().trim(), request.lugar().trim(), request.completado()));
    }

    @Transactional
    public Reto actualizar(Long id, RetoRequest request) {
        Reto reto = buscar(id);
        reto.actualizar(request);
        return repository.save(reto);
    }

    @Transactional
    public void eliminar(Long id) {
        Reto reto = buscar(id);
        repository.delete(reto);
    }

    private Reto buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el reto: " + id));
    }
}
