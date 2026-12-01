package cl.triskeledu.retos;

import jakarta.persistence.*;

@Entity
@Table(name = "retos")
public class Reto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String titulo;
    @Column(nullable = false, length = 240)
    private String descripcion;
    @Column(nullable = false, length = 80)
    private String lugar;
    @Column(nullable = false)
    private boolean completado;

    protected Reto() {}

    public Reto(String titulo, String descripcion, String lugar, boolean completado) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.completado = completado;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getLugar() { return lugar; }
    public boolean isCompletado() { return completado; }

    public void actualizar(RetoRequest request) {
        titulo = request.titulo().trim();
        descripcion = request.descripcion().trim();
        lugar = request.lugar().trim();
        completado = request.completado();
    }
}
