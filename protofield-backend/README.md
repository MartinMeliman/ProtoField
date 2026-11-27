# ProtoField · Backend (Spring Boot)

API REST del **historial de pruebas** que consume la app ProtoField con Retrofit.
Capas: `controller` → `service` → `repository` → MySQL.

## Cómo levantarlo

1. **MySQL:** abrir Laragon y apretar *Start All*. Se usa el usuario `root` sin contraseña. La base `protofield` y la tabla `pruebas` se crean solas.
2. **Abrirlo:** en IntelliJ IDEA, *File → Open* y elegir la carpeta `protofield-backend` (la que tiene el `pom.xml`). IntelliJ lo reconoce como proyecto Maven y descarga las librerías solo. Si pide un JDK, elegir o descargar Java 21.
3. Abrir `ProtofieldBackendApplication.java` y apretar ▶ junto al `main`.
4. (Alternativa sin IntelliJ: con Maven instalado, `mvn spring-boot:run` dentro de la carpeta.)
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
