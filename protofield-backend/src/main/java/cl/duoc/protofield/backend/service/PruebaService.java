package cl.duoc.protofield.backend.service;

import cl.duoc.protofield.backend.exception.ConflictoException;
import cl.duoc.protofield.backend.exception.RecursoNoEncontradoException;
import cl.duoc.protofield.backend.exception.ReglaNegocioException;
import cl.duoc.protofield.backend.model.Prueba;
import cl.duoc.protofield.backend.repository.PruebaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Las reglas de negocio del historial de pruebas.
 * El controlador le pregunta al servicio, y el servicio le pregunta al repositorio.
 */
@Service
public class PruebaService {

    private final PruebaRepository repository;

    public PruebaService(PruebaRepository repository) {
        this.repository = repository;
    }

    /** Todo el historial, o solo el de un equipo si viene equipoId. */
    @Transactional(readOnly = true)
    public List<Prueba> listar(Long equipoId) {
        if (equipoId == null) return repository.findAllByOrderByFechaDesc();
        return repository.findByEquipoIdOrderByFechaDesc(equipoId);
    }

    @Transactional(readOnly = true)
    public Prueba obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la prueba " + id));
    }

    /** POST: guarda una prueba nueva. Si ya existe una con ese id, responde 409. */
    @Transactional
    public Prueba crear(Prueba prueba) {
        if (repository.existsById(prueba.getId())) {
            throw new ConflictoException("Ya existe la prueba " + prueba.getId());
        }
        aplicarReglas(prueba);
        return repository.save(prueba);
    }

    /**
     * PUT: guarda la corrección de una prueba.
     * Si el servidor todavía no la tenía (el teléfono estaba sin señal al guardarla), la crea.
     */
    @Transactional
    public Prueba actualizar(Long id, Prueba prueba) {
        prueba.setId(id);   // manda el id de la ruta, no el del cuerpo
        aplicarReglas(prueba);
        return repository.save(prueba);
    }

    /** DELETE: elimina la prueba. Si no existe, responde 404. */
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe la prueba " + id);
        }
        repository.deleteById(id);
    }

    /**
     * Reglas de negocio (las mismas que valida la app):
     * 1. Si la prueba tiene criterio (mínimo y/o máximo), el servidor calcula si cumple; no confía en lo que llega.
     * 2. Una prueba libre (sin criterio) tiene que traer si cumple o no.
     * 3. Si NO cumple, la observación es obligatoria (mínimo 10 caracteres).
     */
    private void aplicarReglas(Prueba prueba) {
        Double minimo = prueba.getMinimoUsado();
        Double maximo = prueba.getMaximoUsado();
        if (minimo != null || maximo != null) {
            double valor = prueba.getValorMedido();
            boolean cumple = (minimo == null || valor >= minimo) && (maximo == null || valor <= maximo);
            prueba.setAprobada(cumple);
        } else if (prueba.getAprobada() == null) {
            throw new ReglaNegocioException("Una prueba sin criterio debe indicar si cumple o no");
        }

        String observaciones = prueba.getObservaciones() == null ? "" : prueba.getObservaciones().trim();
        if (!prueba.getAprobada() && observaciones.length() < 10) {
            throw new ReglaNegocioException("Si la prueba no cumple, la observación es obligatoria (mínimo 10 caracteres)");
        }
    }
}
