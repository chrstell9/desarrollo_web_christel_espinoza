// consultas sobre la tabla REGISTRO.

package cl.uchile.cc5002.tarea4.repository;

import cl.uchile.cc5002.tarea4.model.Registro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistroRepository extends JpaRepository<Registro, Integer> {

    // registros vigentes, del avistamiento más reciente al más antiguo
    @Query("SELECT r FROM Registro r " +
            "JOIN r.avistamiento a " +
            "WHERE r.eliminado = 0 " +
            "ORDER BY a.diaHora DESC, r.id DESC")
    List<Registro> listarVigentes();

    // Spring arma la consulta a partir del nombre:
    // SELECT COUNT(*) FROM registro WHERE eliminado = ?
    long countByEliminado(Integer eliminado);
}