// consultas sobre la tabla LOG.

package cl.uchile.cc5002.tarea4.repository;

import cl.uchile.cc5002.tarea4.model.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {

    // todos los mensajes, del más reciente al más antiguo
    List<Log> findAllByOrderByFechaDescIdDesc();
}