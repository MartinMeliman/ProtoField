# ProtoField

App Android para **Induztek Ingeniería SpA** (caso DSY1105): digitaliza el protocolo de pruebas eléctricas en terreno. El técnico registra las pruebas en el teléfono, sin internet, y entrega al cliente el protocolo firmado **el mismo día de la visita**. Hoy ese protocolo se pasa a Excel en la oficina días después.

> Todos los datos de la app son ficticios.

## Integrantes

- Integrante A: Martín Meliman
- Integrante B: Ignacio Lapierre

**Planificación:** tablero de Trello con las tareas repartidas entre los dos integrantes → _(pegar aquí el enlace del tablero)_

## Funcionalidades (15 pantallas)

| N° | Pantalla | Rol |
| --- | --- | --- |
| 1 | Login con RUT (dígito verificador módulo 11) | Todos |
| 2 | Visitas: el técnico ve las suyas, el supervisor todas | Ambos |
| 3 | Escanear la etiqueta QR del equipo | Ambos |
| 4 | Visita y protocolo, con condiciones (temperatura, humedad, instrumentos), **clima actual desde la API externa Open-Meteo** y botón "Siguiente" | Técnico |
| 5 | Detalle del equipo: historial comparado, tendencia predictiva, estados y etiqueta QR | Ambos |
| 6 | Nueva prueba con veredicto en vivo según el catálogo; corregir o eliminar una prueba mientras la visita no esté cerrada | Técnico |
| 7 | Registrar o editar equipo con **GPS** y **foto de la placa (cámara)** | Ambos |
| 8 | Cerrar protocolo con firma del cliente en pantalla | Técnico |
| 9 | Protocolo para el cliente | Ambos |
| 10 | Equipos con buscador y filtro por estado | Ambos |
| 11 | Nueva visita (asignar técnico y equipos) | Supervisor |
| 12 | Cambiar estado del equipo con motivo | Supervisor |
| 13 | Catálogo de pruebas por tipo de equipo | Supervisor |
| 14 | Nueva o editar prueba del catálogo | Supervisor |
| 15 | Historial en servidor (pruebas guardadas en el backend, vía Retrofit) | Ambos |

**Requisitos de la pauta:**

- MVVM: Data (`model`, `data`) → ViewModel (`viewmodel`) → Vista (`ui/screen`).
- Formularios validados desde el ViewModel, con íconos, mensajes por campo y animación.
- Persistencia local con **Room** (9 tablas con relaciones) y sesión con **DataStore**.
- Recursos nativos: **GPS** (FusedLocationProvider) y **cámara** (TakePicture + FileProvider). Además, escáner QR (Google Code Scanner).
- Animaciones: sacudón de errores, veredicto en vivo, transiciones entre pantallas, barra de avance, escáner y listas animadas.
- Pruebas unitarias en la app (JUnit + **MockK**: repositorios, ViewModel y reglas) y en el backend (JUnit 5 + Mockito).
- Consumo de API REST con **Retrofit** hacia un microservicio propio en **Spring Boot** con CRUD del historial de pruebas.
- Consumo de una **API externa** (Open-Meteo) con Retrofit, separada de Room y del backend propio.
- APK **release firmado** con llave `.jks`.

## Requisitos cubiertos

| Requisito | Dónde |
| --- | --- |
| MVVM | Modelo: `model/` y `data/` · ViewModel: `viewmodel/` · Vista: `ui/screen/` |
| Room con relaciones | `data/local/AppDatabase.kt` (9 tablas), `entity/` (FK con CASCADE, tabla puente con clave compuesta), `dao/` (consultas con JOIN) |
| Repositorio y transacciones | `data/repository/ProtocoloRepository.kt` (`withTransaction`) |
| Corrutinas | DAO `suspend` + `Flow`; `viewModelScope.launch`, `combine`, `stateIn` en los ViewModels |
| DataStore | `data/local/storage/UserPreferences.kt` (sesión: id, nombre y rol) |
| Login contra Room | `UsuarioDao.buscarPorRut`, `LoginViewModel`, `LoginScreen` (RUT con módulo 11) |
| Formularios validados en el ViewModel | `LoginViewModel`, `PruebaViewModel`, `EquipoViewModel`, `NuevaVisitaViewModel`, `TipoPruebaViewModel`… (UiState + Errores por campo) |
| Recurso nativo 1: GPS | Manifest (`ACCESS_FINE_LOCATION`) → `data/device/UbicacionProvider.kt` → `EquipoViewModel` → `EquipoFormScreen` |
| Recurso nativo 2: cámara | Manifest (`CAMERA` + FileProvider) → `data/device/FotoStorage.kt` → `EquipoViewModel` → `EquipoFormScreen` (`TakePicture`) |
| Escáner y etiqueta QR | `data/device/LectorQr.kt`, `GeneradorQr.kt`, `EscanerScreen` |
| Navegación con argumentos | `navigation/Rutas.kt` (obligatorios y opcionales), `navigation/AppNavigation.kt` |
| Pruebas unitarias | `app/src/test/...` (ver sección *Pruebas unitarias*) y `protofield-backend/src/test/...` |
| API externa | `data/remote/ClimaApiService.kt`, `ClimaRepository.kt` → `VisitaViewModel.traerClima` → hoja *Condiciones de la visita* |
| Microservicio propio | `protofield-backend/` → `data/remote/PruebaApiService.kt`, `PruebaRemoteRepository.kt` → `PruebaViewModel`, `HistorialServidorViewModel` |
| Editar (Update) con regla de negocio | Corregir prueba: `PruebaDao.actualizar`, `ProtocoloRepository.sePuedeCorregir`, `PruebaViewModel.cargarCorreccion` |

## Animaciones

| # | Animación | Dónde |
| --- | --- | --- |
| 1 | Transición entre pantallas (`slideInHorizontally` + `fadeIn`) | `navigation/AppNavigation.kt` |
| 2 | Sacudón del campo con error (`Animatable`) y mensaje que aparece (`AnimatedVisibility`) | `ui/components/CampoTexto.kt` |
| 3 | Veredicto en vivo: escala y color verde/rojo (`scaleIn`, `animateColorAsState`) | `ui/screen/PruebaFormScreen.kt` |
| 4 | Línea que barre el visor del escáner (`rememberInfiniteTransition`) | `ui/screen/EscanerScreen.kt` |
| 5 | Barra de avance de la visita (`animateFloatAsState`) | `ui/components/TarjetaVisita.kt` |
| 6 | Listas animadas (`animateItem`) y pestañas (`AnimatedContent`) | `VisitasScreen`, `EquiposScreen`, `DetalleEquipoScreen` |
| 7 | Foto con fundido (Coil `crossfade`) | `ui/components/FotoEquipo.kt` |

## Cómo ejecutar

1. Abrir la carpeta en **Android Studio** y esperar el **Gradle Sync**. Gradle usa Java 21 (`gradle/gradle-daemon-jvm.properties`); si no está instalado, lo descarga solo.
2. Usar un emulador con **Google Play** (lo necesita el escáner QR) o un teléfono con Android 7.0 o más.
3. Ejecutar ▶ `app`. La primera vez se cargan los datos de ejemplo.
4. Entrar con un usuario de prueba:
   - Técnico: **12.345.678-5**
   - Supervisora: **15.432.876-9**
   - Contraseña: cualquiera de 6 o más caracteres
5. Pruebas unitarias: clic derecho en la carpeta `cl.duoc.protofield (test)` → **Run 'Tests in protofield'** (o **Run with Coverage** para ver la cobertura).

Para el GPS en el emulador: *Extended controls → Location → Set location*.

## Backend y Retrofit

El historial de pruebas también se guarda en un backend Spring Boot con MySQL, en la carpeta [`protofield-backend`](protofield-backend/README.md). Hay que levantarlo antes de abrir la app.

- La app guarda cada prueba en Room y después la manda al backend con Retrofit: **POST** al crearla, **PUT** al corregirla y **DELETE** al eliminarla.
- La pantalla **Historial en servidor** (menú de la cuenta, arriba a la derecha) lista lo que tiene el backend con **GET**.
- Si el backend no responde, la prueba igual queda en el teléfono y la app avisa.
- Código: `data/remote/` (`RetrofitClient`, `PruebaApiService`, `PruebaDto`, `PruebaRemoteRepository`).
- En el emulador la dirección es `http://10.0.2.2:8080/`. En un celular real hay que poner la IPv4 del computador en `RetrofitClient.BASE_URL`.

## Endpoints utilizados

**Microservicio propio** (Spring Boot + MySQL, carpeta `protofield-backend`). Desde el emulador: `http://10.0.2.2:8080/`

| Método | Endpoint | Uso en la app |
| --- | --- | --- |
| GET | `/api/pruebas` | Pantalla *Historial en servidor* |
| GET | `/api/pruebas/{id}` | Consultar una prueba |
| POST | `/api/pruebas` | Al guardar una prueba nueva |
| PUT | `/api/pruebas/{id}` | Al corregir una prueba |
| DELETE | `/api/pruebas/{id}` | Al eliminar una prueba |

**API externa** ([Open-Meteo](https://open-meteo.com/), gratuita y sin registro). Se usa en la hoja *Condiciones de la visita*, botón **"Traer clima actual"**: llena la temperatura y la humedad con el clima de ahora en la comuna de la instalación (el técnico puede corregirlas).

| Método | Endpoint | Para qué |
| --- | --- | --- |
| GET | `https://geocoding-api.open-meteo.com/v1/search?name={comuna}&countryCode=CL` | Latitud y longitud de la comuna |
| GET | `https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=temperature_2m,relative_humidity_2m` | Temperatura y humedad actuales |

## Pruebas unitarias

**App** (`app/src/test/java/cl/duoc/protofield/`), con JUnit 4, **MockK** y `kotlinx-coroutines-test`:

| Archivo | Qué prueba |
| --- | --- |
| `PruebaRemoteRepositoryTest` | Repositorio del microservicio: POST, PUT, DELETE y GET, sin conexión, error del servidor y reemplazo por PUT si el id ya existe (backend simulado con MockK) |
| `ClimaRepositoryTest` | Repositorio de la API externa: clima de la comuna, comuna no encontrada, sin internet y error de la API |
| `HistorialServidorViewModelTest` | ViewModel del historial en servidor: carga, error sin conexión, error del servidor y reintentar |
| `ReglasTest` | Reglas de negocio: RUT módulo 11, criterio mínimo/máximo, alerta del 25 % y tendencia |
| `PruebaDtoTest` | Conversión de la prueba de Room al DTO que viaja al backend |

**Backend** (`protofield-backend/src/test/...`), con JUnit 5 y Mockito: `PruebaServiceTest` prueba las reglas de negocio del servidor (calcula si cumple, exige observación si no cumple, conflicto por id repetido, 404 al eliminar o buscar una prueba que no existe). En IntelliJ: clic derecho → **Run 'PruebaServiceTest'**.

## APK firmado y llave

- Llave: `firma/protofield.jks` (alias `key0`).
- Configuración de la firma: `app/build.gradle.kts` (`signingConfigs.release`), con los datos en `keystore.properties` (ver `keystore.properties.ejemplo`).
- APK release firmado: `firma/app-release.apk`.
- Para generarlo: *Build → Generate Signed App Bundle or APK → APK → firma/protofield.jks → release*.

![APK firmado](firma/captura-apk.png)

![Llave .jks](firma/captura-jks.png)

## Tecnologías

Kotlin 2.0.21 · Jetpack Compose · Material 3 · Navigation Compose 2.9.5 · Room 2.6.1 (KSP) · DataStore 1.1.1 · Coil 2.7.0 · Play Services Location 21.3.0 · Play Services Code Scanner 16.1.0 · ZXing 3.5.3 · Retrofit 2.11.0 · Gson · OkHttp 4.12.0 · MockK · Open-Meteo · Spring Boot · MySQL · JUnit 5 · Mockito
