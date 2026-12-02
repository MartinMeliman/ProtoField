package cl.duoc.protofield.backend.service;

import cl.duoc.protofield.backend.exception.ConflictoException;
import cl.duoc.protofield.backend.exception.RecursoNoEncontradoException;
import cl.duoc.protofield.backend.exception.ReglaNegocioException;
import cl.duoc.protofield.backend.model.Prueba;
import cl.duoc.protofield.backend.repository.PruebaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de las reglas de negocio del historial de pruebas.
 * El repositorio (MySQL) se simula con Mockito, así que no hace falta Laragon para correrlas.
 * Se ejecutan en IntelliJ: clic derecho en la clase -> Run 'PruebaServiceTest'.
 */
class PruebaServiceTest {

    private PruebaRepository repository;
    private PruebaService service;

    @BeforeEach
    void preparar() {
        repository = mock(PruebaRepository.class);
        service = new PruebaService(repository);
        // save devuelve la misma prueba que recibe
        when(repository.save(any(Prueba.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    /** Prueba de ejemplo: Resistencia de aislamiento con mínimo 1000 MΩ. */
    private Prueba prueba(long id, double valor, Boolean aprobada, String observaciones) {
        Prueba p = new Prueba();
        p.setId(id);
        p.setEquipoId(3L);
        p.setCodigoEquipo("TR-001");
        p.setTipoPrueba("Resistencia de aislamiento");
        p.setValorMedido(valor);
        p.setUnidad("MΩ");
        p.setMinimoUsado(1000.0);
        p.setTemperaturaAmbiente(18.0);
        p.setTecnico("Juan Pérez");
        p.setAprobada(aprobada);
        p.setObservaciones(observaciones);
        p.setFecha(1_700_000_000_000L);
        return p;
    }

    @Test
    void crearCalculaQueCumpleAunqueLaAppDigaQueNo() {
        when(repository.existsById(7L)).thenReturn(false);

        Prueba guardada = service.crear(prueba(7, 1500, false, ""));

        assertTrue(guardada.getAprobada());          // 1500 >= 1000: el servidor corrige el veredicto
        verify(repository).save(guardada);
    }

    @Test
    void crearRechazaPruebaQueNoCumpleSinObservacion() {
        when(repository.existsById(7L)).thenReturn(false);

        assertThrows(ReglaNegocioException.class, () -> service.crear(prueba(7, 800, true, "")));
        verify(repository, never()).save(any(Prueba.class));
    }

    @Test
    void crearAceptaPruebaQueNoCumpleConObservacion() {
        when(repository.existsById(7L)).thenReturn(false);

        Prueba guardada = service.crear(prueba(7, 800, true, "Humedad alta en la celda, se repite la prueba"));

        assertFalse(guardada.getAprobada());         // 800 < 1000: no cumple
    }

    @Test
    void crearConIdRepetidoLanzaConflicto() {
        when(repository.existsById(7L)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> service.crear(prueba(7, 1500, true, "")));
    }

    @Test
    void pruebaLibreSinVeredictoNoSePuedeGuardar() {
        Prueba libre = prueba(7, 50, null, "");
        libre.setMinimoUsado(null);                   // sin criterio: el técnico debe decir si cumple
        when(repository.existsById(7L)).thenReturn(false);

        assertThrows(ReglaNegocioException.class, () -> service.crear(libre));
    }

    @Test
    void actualizarUsaElIdDeLaRuta() {
        Prueba datos = prueba(99, 1200, true, "");

        Prueba guardada = service.actualizar(7L, datos);

        assertEquals(7L, guardada.getId());           // manda el id de la URL, no el del cuerpo
        assertTrue(guardada.getAprobada());
    }

    @Test
    void eliminarPruebaQueNoExisteLanza404() {
        when(repository.existsById(15L)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(15L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void eliminarPruebaQueExisteLaBorra() {
        when(repository.existsById(7L)).thenReturn(true);

        service.eliminar(7L);

        verify(repository).deleteById(7L);
    }

    @Test
    void obtenerDevuelveLaPruebaOLanza404() {
        Prueba p = prueba(7, 1500, true, "");
        when(repository.findById(7L)).thenReturn(Optional.of(p));
        when(repository.findById(8L)).thenReturn(Optional.empty());

        assertSame(p, service.obtener(7L));
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtener(8L));
    }

    @Test
    void listarSinEquipoTraeTodoYConEquipoFiltra() {
        List<Prueba> todas = List.of(prueba(7, 1500, true, ""));
        when(repository.findAllByOrderByFechaDesc()).thenReturn(todas);
        when(repository.findByEquipoIdOrderByFechaDesc(3L)).thenReturn(todas);

        assertEquals(todas, service.listar(null));
        assertEquals(todas, service.listar(3L));
    }
}
