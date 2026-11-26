package cl.duoc.protofield.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Se lanza al crear una prueba con un id que ya existe. Spring responde 409 Conflict. */
@ResponseStatus(HttpStatus.CONFLICT)
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
