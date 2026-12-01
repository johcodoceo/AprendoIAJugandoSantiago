package cl.triskeledu.retos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RetoRequest(
    @NotBlank @Size(max = 80) String titulo,
    @NotBlank @Size(max = 240) String descripcion,
    @NotBlank @Size(max = 80) String lugar,
    boolean completado
) {}
