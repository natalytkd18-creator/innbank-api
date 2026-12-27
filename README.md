# Innbank API

API REST de un banco hecha con **Spring Boot 4**. Permite registrar clientes, abrirles cuentas de ahorro o corriente, hacer depósitos, retiros y transferencias, y consultar el historial de movimientos por fechas con paginación.

- Las transferencias son **todo o nada**: si algo falla, no se guarda ningún movimiento.
- Todos los errores regresan el **mismo formato JSON**.
- Documentación interactiva con **Swagger UI**.

---

## Requisitos

| Herramienta | Versión |
|---|---|
| Java (JDK) | 21 o superior |
| MySQL | 8 |
| Git | cualquier versión reciente |
| Maven | no hace falta instalarlo: el proyecto trae el wrapper `mvnw` |

Comprueba que los tienes:

```bash
java -version
mysql --version
git --version
```

---

## Cómo correrlo en 5 minutos

### Opción A: con el .jar del Release (sin compilar)

1. Descarga `innbank-api-4.0.0.jar` desde **Releases → v4.0** en GitHub.
2. Crea la base de datos en MySQL (paso 2 de la opción B).
3. Indica tu contraseña de MySQL y arranca con el perfil **prod**:

```powershell
# Windows (PowerShell)
$env:DB_PASSWORD="tu_contraseña"
java -jar innbank-api-4.0.0.jar --spring.profiles.active=prod
```

```bash
# Mac / Linux
DB_PASSWORD=tu_contraseña java -jar innbank-api-4.0.0.jar --spring.profiles.active=prod
```

4. Abre **http://localhost:8080/swagger-ui.html**

### Opción B: desde el código

**1. Clonar**

```bash
git clone <URL-del-repositorio>
cd innbank/innbank-api
```

**2. Crear la base de datos**

```sql
CREATE DATABASE innbank;
```

Después crea las tablas `cliente`, `cuenta` y `movimiento`. El proyecto usa `ddl-auto=none`, así que **Hibernate no las crea**.

**3. Generar el .jar**

```bash
# Windows
.\mvnw.cmd clean package

# Mac / Linux
./mvnw clean package
```

Queda en `target/innbank-api-4.0.0.jar`.

**4. Arrancar con el perfil prod**

```powershell
$env:DB_PASSWORD="tu_contraseña"
java -jar target/innbank-api-4.0.0.jar --spring.profiles.active=prod
```

Cuando aparezca `Started InnbankApiApplication`, la API está lista en **http://localhost:8080**.

### Variables del perfil prod

| Variable | Para qué | Valor si no la defines |
|---|---|---|
| `DB_URL` | URL de MySQL | `jdbc:mysql://localhost:3306/innbank` |
| `DB_USER` | Usuario de MySQL | `root` |
| `DB_PASSWORD` | Contraseña de MySQL | vacía |
| `PORT` | Puerto del servidor | `8080` |

---

## Documentación (Swagger UI)

| Qué | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI en JSON | http://localhost:8080/v3/api-docs |

Cada endpoint muestra sus respuestas correctas y sus **respuestas de error** (400, 404, 409) con el formato del error. Desde ahí se puede probar con el botón **Try it out**.

---

## Endpoints

### Clientes (`/api/v4`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/v4/clientes` | Lista todos los clientes | 200 |
| GET | `/api/v4/clientes/{numero}` | Busca un cliente | 200, 404 |
| POST | `/api/v4/clientes` | Registra un cliente | 201, 400 |

### Cuentas (`/api/v4`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/v4/clientes/{numero}/cuentas` | Lista las cuentas de un cliente | 200, 404 |
| POST | `/api/v4/clientes/{numero}/cuentas` | Abre una cuenta AHORRO o CORRIENTE con saldo 0 | 201, 400, 404 |

### Movimientos (`/api`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| POST | `/api/cuentas/{idCuenta}/depositos` | Deposita en una cuenta | 201, 400, 404 |
| POST | `/api/cuentas/{idCuenta}/retiros` | Retira de una cuenta | 201, 400, 404, 409 |
| GET | `/api/cuentas/{idCuenta}/movimientos?desde=2026-12-01&hasta=2026-12-31&page=0&size=10` | Historial por fechas, del más reciente al más antiguo (máx. 50 por página) | 200, 400, 404 |

### Transferencias (`/api`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| POST | `/api/transferencias` | Transfiere entre dos cuentas (todo o nada) | 201, 400, 404, 409 |

### Ejemplos de body

```json
// POST /api/v4/clientes
{ "nombre": "Ana", "apellidoPaterno": "López", "apellidoMaterno": "Ruiz",
  "telefono": "5512345678", "correo": "ana@correo.com", "pin": "1234" }

// POST /api/v4/clientes/1/cuentas
{ "tipo": "AHORRO" }

// POST /api/cuentas/1/depositos   y   POST /api/cuentas/1/retiros
{ "monto": 500 }

// POST /api/transferencias
{ "idCuentaOrigen": 1, "idCuentaDestino": 2, "monto": 100 }
```

### Formato de error

```json
{
  "timestamp": "2026-12-22T19:40:00",
  "status": 409,
  "error": "Conflict",
  "mensaje": "Saldo insuficiente en la cuenta 1",
  "ruta": "/api/transferencias"
}
```

| Código | Cuándo ocurre |
|---|---|
| 400 Bad Request | Datos inválidos: campos vacíos, correo mal escrito, monto ≤ 0, fechas al revés, misma cuenta de origen y destino |
| 404 Not Found | El cliente o la cuenta no existen |
| 409 Conflict | Saldo insuficiente |

---

## Diagrama de capas

```mermaid
flowchart TD
    A[Cliente HTTP<br/>Postman / Swagger UI] -->|JSON| B
    subgraph B[Controller]
        B1[ClienteController]
        B2[CuentaController]
        B3[MovimientoController]
        B4[TransferenciaController]
    end
    B -->|DTO validado con @Valid| C
    subgraph C[Service]
        C1[ClienteService]
        C2[CuentaService]
        C3[MovimientoService]
        C4[TransferenciaService]
    end
    C -->|Entidades| D
    subgraph D[Repository]
        D1[ClienteRepository]
        D2[CuentaRepository]
        D3[MovimientoRepository]
    end
    D -->|JPA / Hibernate| E[(MySQL<br/>cliente · cuenta · movimiento)]
    B -. excepciones .-> F[ManejadorDeErrores<br/>@RestControllerAdvice]
    C -. excepciones .-> F
    F -->|ErrorDto: 400 · 404 · 409| A
```

| Capa | Paquete | Qué hace |
|---|---|---|
| Controller | `controller` | Recibe las peticiones HTTP, valida el body con `@Valid`, regresa el código HTTP y documenta Swagger |
| DTO | `dto` | Objetos de entrada (`...Request`) y salida (`...Response`, `...Dto`); las entidades nunca se exponen |
| Service | `service`, `service.implement` | Reglas de negocio y transacciones (`@Transactional`) |
| Repository | `repository` | Acceso a datos con Spring Data JPA |
| Entity | `entity` | Clases mapeadas a las tablas de MySQL |
| Manejo de errores | `controller.ManejadorDeErrores` | Convierte las excepciones en un `ErrorDto`: `IllegalArgumentException` y validación → 400, `NoSuchElementException` → 404, `IllegalStateException` → 409 |
| Configuración | `config` | Datos generales de Swagger (`OpenApiConfig`) |

---

## Pruebas y cobertura

![Cobertura](https://img.shields.io/badge/cobertura-92%25-brightgreen)

La cobertura se mide con **JaCoCo**. El build falla si la cobertura de líneas baja de **70 %**.

| Métrica | Resultado | Mínimo |
|---|---|---|
| Cobertura de líneas | **92 %** | 70 % |

> No se miden los DTO (solo guardan datos), la clase `InnbankApiApplication` ni el código que genera Lombok.

```bash
# Correr todas las pruebas y revisar la cobertura
.\mvnw.cmd clean verify
```

El reporte queda en `target/site/jacoco/index.html`. `InnbankApiApplicationTests` necesita MySQL encendido.

| Clase de prueba | Tipo | Qué revisa |
|---|---|---|
| `TransferenciaControllerTest` | `@WebMvcTest` | `POST /api/transferencias`: 201, 400, 404 y 409 con el cuerpo de error |
| `MovimientoRepositoryTest` | `@DataJpaTest` (H2 en memoria) | Historial por fechas: filtro por cuenta y rango, orden y paginación |
| `TransferenciaServiceTest` | Unitaria (JUnit 5 + Mockito) | Exitosa, saldo insuficiente, cuenta inexistente, misma cuenta; sin `save` cuando falla |
| `MovimientoServiceTest` | Unitaria | Depósitos, retiros e historial |
| `ClienteServiceTest` | Unitaria | Listar, buscar y registrar clientes |
| `CuentaServiceTest` | Unitaria | Listar y abrir cuentas |
| `InnbankApiApplicationTests` | `@SpringBootTest` | La aplicación arranca completa |

---

## Tecnologías

Java 21 · Spring Boot 4.2 · Spring Web MVC · Spring Data JPA (Hibernate 7) · Bean Validation · MySQL 8 · Lombok · SLF4J · springdoc-openapi (Swagger UI) · JUnit 5 · Mockito · H2 (pruebas) · JaCoCo · Maven
