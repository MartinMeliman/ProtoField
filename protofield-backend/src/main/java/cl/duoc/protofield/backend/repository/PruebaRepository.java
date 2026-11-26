package cl.duoc.protofield.backend.repository;

import cl.duoc.protofield.backend.model.Prueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a la tabla "pruebas" de MySQL.
 * Al extender JpaRepository ya vienen hechos save, findById, findAll, existsById y deleteById.
 * Aquí solo se agregan las consultas propias, y JPA las arma a partir del nombre del método.
 */
@Repository
public interface PruebaRepository extends JpaRepository<Prueba, Long> {

    /** Todo el historial, de la prueba más nueva a la más antigua. */
    List<Prueba> findAllByOrderByFechaDesc();

    /** El historial de un solo equipo, de la más nueva a la más antigua. */
    List<Prueba> findByEquipoIdOrderByFechaDesc(Long equipoId);
}
