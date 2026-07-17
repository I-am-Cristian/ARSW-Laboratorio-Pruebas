# Estrategia integral de pruebas para aplicaciones web y microservicios

## Contexto

El propósito de este laboratorio es construir evidencia repetible sobre la calidad de una aplicación web. Comprobar manualmente que una funcionalidad responde no es suficiente: también se debe validar la lógica de negocio de forma aislada, el contrato HTTP, la integración con persistencia, los flujos que realiza un usuario, el comportamiento bajo carga y la ejecución automática de estas verificaciones dentro de un pipeline.

Para desarrollar el laboratorio se construyó una aplicación de pedidos. El backend recibe solicitudes para crear y consultar pedidos, persiste la información mediante Spring Data JPA y aplica una regla que impide crear pedidos cuyo total sea superior a `5.000.000`. La aplicación también incluye una interfaz web pequeña, suficiente para automatizar los flujos críticos mediante un navegador real.

## Objetivos 

- Validar las reglas de negocio de forma aislada.
- Comprobar códigos HTTP, validaciones y respuestas JSON.
- Verificar la interacción entre servicio, repositorio y base de datos.
- Ejecutar la persistencia contra una instancia real de PostgreSQL.
- Automatizar los flujos principales desde un navegador.
- Medir latencia, errores y percentil 95 bajo carga concurrente.
- Automatizar pruebas y publicación de reportes en integración continua.

## Ejecución

```powershell
mvn spring-boot:run
```

Abrir en el navegador:

```text
http://localhost:8080
```

![alt text](resources/image.png)

## Pruebas unitarias con JUnit y Mockito

La clase `OrderServiceTest` aísla `OrderService` mediante un `OrderRepository` simulado.

| Caso | Propósito |
|---|---|
| `shouldCreateOrderWhenRequestIsValid` | Verifica ID, cliente, total, estado, fecha y llamada al repositorio |
| `shouldRejectOrderWhenTotalExceedsLimit` | Comprueba la regla de máximo y que no se persista el pedido |
| `shouldFindExistingOrder` | Valida la actividad de consulta de un pedido existente |
| `shouldThrowWhenOrderDoesNotExist` | Valida la excepción cuando el pedido no existe |

Ejecutar:

```powershell
mvn "-Dtest=OrderServiceTest" test
```

![alt text](resources/image-1.png)

Vemos cuatro pruebas aprobadas.

## Pruebas de API con MockMvc

`OrderControllerTest` usa `@WebMvcTest` y reemplaza el servicio por un mock. Se valida el comportamiento de la capa web sin iniciar un servidor HTTP real.

| Caso | Validaciones principales |
|---|---|
| `shouldCreateOrder` | HTTP 201, ID, cliente y estado JSON |
| `shouldRejectInvalidRequest` | HTTP 400 para cliente vacío y total negativo; servicio no invocado |
| `shouldGetOrderById` | HTTP 200, ID, cliente y estado |

Ejecutar:

```powershell
mvn "-Dtest=OrderControllerTest" test
```

![alt text](resources/image-2.png)

tres pruebas aprobadas.

## Pruebas de integración

**Integración con H2**

`OrderIntegrationTest` utiliza `@SpringBootTest`. Levanta el contexto, crea un pedido mediante el servicio, lo persiste en H2 y lo consulta nuevamente. Así se comprueba la colaboración entre servicio, repositorio, JPA y base de datos.

```powershell
mvn "-Dtest=OrderIntegrationTest" test
```

![alt text](resources/image-3.png)

**Integración con PostgreSQL y Testcontainers**

`PostgresContainerTest` crea un contenedor efímero basado en `postgres:16-alpine` y reemplaza dinámicamente la URL, el usuario y la contraseña de la fuente de datos.

```powershell
mvn "-Dtest=PostgresContainerTest" test
```

![alt text](resources/image-4.png)

**Diferencia entre los tipos de prueba**

| Tipo | Alcance | Rapidez | Confianza | Costo de mantenimiento |
|---|---|---:|---:|---:|
| JUnit + Mockito | Una unidad y sus reglas; dependencias simuladas | Muy alta | Media | Bajo |
| MockMvc | Rutas, validación, estados HTTP y JSON | Alta | Media-alta | Medio |
| SpringBootTest + H2 | Contexto, servicio, JPA y base en memoria | Media | Alta | Medio-alto |
| Testcontainers | Integración contra PostgreSQL real | Baja | Muy alta | Alto |

## Pruebas E2E con Playwright

Playwright inicia automáticamente el backend con Maven según `playwright.config.js`. Los componentes usan `data-testid`, evitando selectores frágiles basados en estilos o posiciones.

Escenarios implementados:

| Escenario | Datos | Flujo | Resultado esperado |
|---|---|---|---|
| Crear pedido | `CUS-01`, `120000` | Completar formulario y crear | Se muestra `CREATED` |
| Rechazar total superior | `CUS-02`, `6000000` | Enviar pedido sobre el máximo | Se muestra mensaje de valor máximo |
| Consultar pedido | `CUS-03`, `250000` | Crear, reutilizar ID y consultar | Resultado contiene cliente y `CREATED` |

Ejecutar:

```powershell
cd frontend-tests
npm.cmd test
```

![alt text](resources/image-5.png)

Resultado : `3 passed`.

## Pruebas de carga con k6

El archivo `load-tests/orders-load.js` crea pedidos concurrentemente. El perfil de carga es:

| Etapa | Duración | Usuarios objetivo |
|---|---:|---:|
| Subida inicial | 20 s | 10 |
| Carga máxima | 30 s | 30 |
| Descenso | 20 s | 0 |

**Ejecución con k6**

```powershell
mvn spring-boot:run
```

```powershell
k6 run load-tests/orders-load.js
```

![alt text](resources/image-6.png)

## Ejecución completa y cobertura

Ejecutar toda la validación backend:

```powershell
mvn clean verify
```

Este comando compila, ejecuta las pruebas y genera:

- Reportes JUnit: `target/surefire-reports/`.
- Reporte JaCoCo: `target/site/jacoco/index.html`.
- Aplicación empaquetada: `target/testing-lab-1.0.0-SNAPSHOT.jar`.

Abrir cobertura :

```powershell
Start-Process target/site/jacoco/index.html
```

![alt text](resources/image-7.png)

## Conclusiones

1. La combinación de JUnit, Mockito, MockMvc y SpringBootTest permite validar progresivamente desde una regla aislada hasta la integración completa de las capas del backend.
2. H2 ofrece retroalimentación rápida, mientras que PostgreSQL con Testcontainers proporciona mayor confianza sobre el comportamiento real de persistencia.
3. Los tres escenarios Playwright protegen los flujos principales del usuario: creación correcta, rechazo de un valor inválido y consulta por identificador.
4. Los thresholds de k6 convierten objetivos de rendimiento en criterios automáticos: menos de 5 % de errores, p95 inferior a 800 ms y más de 95 % de checks aprobados.
5. GitHub Actions vuelve repetible la validación y conserva reportes de cobertura y E2E como evidencia de cada cambio.
6. El laboratorio cubre los entregables funcionales solicitados. Para cerrar la evidencia de ejecución en el equipo del estudiante solo falta iniciar Docker, ejecutar Testcontainers y k6, registrar las métricas reales y anexar las capturas indicadas.

