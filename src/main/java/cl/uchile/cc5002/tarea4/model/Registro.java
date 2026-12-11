// representa la tabla REGISTRO (fotos y videos de cada avistamiento).
// la columna "eliminado" es nueva (modificaciones-base-datos.sql): 0 = vigente, 1 = eliminado.
// no se borra la fila de verdad, solo se marca con eliminado = 1 (borrado lógico).

package cl.uchile.cc5002.tarea4.model;

import jakarta.persistence.*;

@Entity
@Table(name = "registro")
public class Registro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ejemplo: "uploads/20261005225938_IMG_4126.JPG" (se sirve en /uploads/...)
    @Column(name = "ruta_archivo", nullable = false)
    private String rutaArchivo;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    // desde el avistamiento sacamos fecha_hora, y desde su voluntario el email y la comuna
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "avistamiento_id", nullable = false)
    private Avistamiento avistamiento;

    @Column(name = "eliminado", nullable = false)
    private Integer eliminado = 0;

    // true si el archivo es video (para usar <video> en vez de <img> en la galería)
    public boolean isVideo() {
        String r = rutaArchivo.toLowerCase();
        return r.endsWith(".mp4") || r.endsWith(".webm") || r.endsWith(".ogg") || r.endsWith(".mov");
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = rutaArchivo; }

    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }

    public Avistamiento getAvistamiento() { return avistamiento; }
    public void setAvistamiento(Avistamiento avistamiento) { this.avistamiento = avistamiento; }

    public Integer getEliminado() { return eliminado; }
    public void setEliminado(Integer eliminado) { this.eliminado = eliminado; }
}
