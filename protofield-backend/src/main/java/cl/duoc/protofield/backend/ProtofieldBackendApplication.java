package cl.duoc.protofield.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada: levanta el servidor en el puerto 8080. */
@SpringBootApplication
public class ProtofieldBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProtofieldBackendApplication.class, args);
    }
}
