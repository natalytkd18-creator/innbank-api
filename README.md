# Innbank API

API REST de un banco hecha con **Spring Boot**: registro de clientes, apertura de cuentas (AHORRO o CORRIENTE), depósitos, retiros, transferencias (todo o nada) e historial de movimientos por fechas con paginación.

## Pruebas y cobertura

![Cobertura](https://img.shields.io/badge/cobertura-92%25-brightgreen)

La cobertura se mide con **JaCoCo**. El build falla si la cobertura de líneas baja de **70 %**.

| Métrica | Resultado | Mínimo |
|---|---|---|
| Cobertura de líneas | **92 %** | 70 % |

> No se miden los DTO (solo guardan datos), la clase `InnbankApiApplication` ni el código que genera Lombok.

### Cómo correr las pruebas y ver la cobertura

```bash
# Windows
.\mvnw.cmd clean verify

# Mac / Linux
./mvnw clean verify
```

- Si todo sale bien aparece `BUILD SUCCESS` y `All coverage checks have been met`.
- El reporte se abre en el navegador: `target/site/jacoco/index.html`

> `InnbankApiApplicationTests` levanta la aplicación completa y necesita MySQL encendido.

### Qué se prueba

| Clase de prueba | Tipo | Qué revisa |
|---|---|---|
| `TransferenciaControllerTest` | `@WebMvcTest` | `POST /api/transferencias` responde 201, 400 (validación y misma cuenta), 404 y 409 con el cuerpo de error |
| `MovimientoRepositoryTest` | `@DataJpaTest` (H2 en memoria) | Historial por fechas: filtra por cuenta y rango, orden del más reciente al más antiguo y paginación |
| `TransferenciaServiceTest` | Unitaria (JUnit 5 + Mockito) | Transferencia exitosa, saldo insuficiente, cuenta inexistente y misma cuenta; sin `save` cuando falla |
| `MovimientoServiceTest` | Unitaria | Depósitos, retiros e historial |
| `ClienteServiceTest` | Unitaria | Listar, buscar y registrar clientes |
| `CuentaServiceTest` | Unitaria | Listar y abrir cuentas |
| `InnbankApiApplicationTests` | `@SpringBootTest` | La aplicación arranca completa |
