package cl.duoc.protofield.backend.controller;

import cl.duoc.protofield.backend.model.Prueba;
import cl.duoc.protofield.backend.service.PruebaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Recibe las peticiones HTTP de la app en /api/pruebas.
 * Cada método corresponde a una función del PruebaApiService de Android.
 */
@RestController
@RequestMapping("/api/pruebas")
public class PruebaController {

    private final PruebaService service;

    public PruebaController(PruebaService service) {
        this.service = service;
    }

    // GET /api/pruebas            -> todo el historial
    // GET /api/pruebas?equipoId=3 -> solo el historial del equipo 3
    @GetMapping
    public List<Prueba> getAll(@RequestParam(required = false) Long equipoId) {
        return service.listar(equipoId);
    }

    // GET /api/pruebas/{id}
    @GetMapping("/{id}")
    public Prueba getById(@PathVariable Long id) {
        return service.obtener(id);
    }

    // POST /api/pruebas -> responde 201 Created con la prueba guardada
    @PostMapping
    public ResponseEntity<Prueba> create(@Valid @RequestBody Prueba prueba) {
        Prueba creada = service.crear(prueba);
        return ResponseEntity.created(URI.create("/api/pruebas/" + creada.getId())).body(creada);
    }

    // PUT /api/pruebas/{id} -> guarda la corrección
    @PutMapping("/{id}")
    public Prueba update(@PathVariable Long id, @Valid @RequestBody Prueba prueba) {
        return service.actualizar(id, prueba);
    }

    // DELETE /api/pruebas/{id} -> responde 204 No Content
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.eliminar(id);
    }
}
