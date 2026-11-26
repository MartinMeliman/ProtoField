# ProtoField · Backend (Spring Boot)

API REST del **historial de pruebas** que consume la app ProtoField con Retrofit.
Capas: `controller` → `service` → `repository` → MySQL.

## Cómo levantarlo

1. **MySQL:** abrir Laragon y apretar *Start All*. Se usa el usuario `root` sin contraseña. La base `protofield` y la tabla `pruebas` se crean solas.
2. **Proyecto:** generar el esqueleto en [Spring Initializr](https://start.spring.io/#!type=maven-project&language=java&packaging=jar&jvmVersion=21&groupId=cl.duoc&artifactId=protofield-backend&name=protofield-backend&packageName=cl.duoc.protofield.backend&dependencies=web,data-jpa,mysql,validation) con esa configuración: Maven, Java 21, paquete `cl.duoc.protofield.backend` y las dependencias Spring Web, Spring Data JPA, MySQL Driver y Validation. Descargar el zip y descomprimirlo.
3. Copiar encima la carpeta `src` de este repositorio, reemplazando los archivos que pregunte.
4. Abrir la carpeta en VS Code (o IntelliJ) y ejecutar `ProtofieldBackendApplication`, o en una terminal `./mvnw spring-boot:run` (en Windows, `mvnw spring-boot:run`).
5. Cuando la consola diga `Tomcat started on port 8080`, abrir <http://localhost:8080/api/pruebas> en el navegador. Debe responder `[]`.

Desde el emulador, la app llega al backend con `http://10.0.2.2:8080/`.

## Endpoints

| Método | Ruta | Qué hace | Respuesta |
|---|---|---|---|
| GET | `/api/pruebas` | Todo el historial, de la más nueva a la más antigua | 200 + lista |
| GET | `/api/pruebas?equipoId=3` | Historial de un equipo | 200 + lista |
| GET | `/api/pruebas/{id}` | Una prueba | 200, o 404 si no existe |
| POST | `/api/pruebas` | Crea una prueba (el `id` viene de Room) | 201, o 409 si el id ya existe |
| PUT | `/api/pruebas/{id}` | Guarda la corrección (si no existía, la crea) | 200 |
| DELETE | `/api/pruebas/{id}` | Elimina la prueba | 204, o 404 si no existe |

Si el JSON no trae los campos obligatorios, o la prueba no cumple y no trae observación, responde **400**.

## Reglas de negocio (en `PruebaService`)

1. Si la prueba tiene criterio (mínimo y/o máximo), el servidor calcula si cumple y no confía en lo que llega.
2. Una prueba libre (sin criterio) tiene que indicar si cumple o no.
3. Si no cumple, la observación es obligatoria (mínimo 10 caracteres).

## Ejemplo para Postman (POST `/api/pruebas`, Body → raw → JSON)

```json
{
  "id": 100,
  "equipoId": 1,
  "codigoEquipo": "TR-001",
  "visitaId": null,
  "tipoPrueba": "Resistencia de aislamiento",
  "valorMedido": 1500,
  "unidad": "MΩ",
  "minimoUsado": 1000,
  "maximoUsado": null,
  "temperaturaAmbiente": 18,
  "tecnico": "Juan Pérez",
  "observaciones": "",
  "aprobada": true,
  "fecha": 1764000000000
}
```

Los datos son ficticios.
