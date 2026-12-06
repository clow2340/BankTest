# Bank Test

API bancaria de prueba con Java 17, Spring Boot, MySQL y RabbitMQ. Los servicios usan arquitectura hexagonal y comparten el esquema `bank_test`.

| Servicio | URL local | Responsabilidad |
| --- | --- | --- |
| Clientes-Personas | `http://localhost:8081` | Alta, consulta, actualización y baja lógica de clientes |
| Cuentas-Movimientos | `http://localhost:8082` | Cuentas, depósitos, retiros y reportes |
| RabbitMQ Management | `http://localhost:15673` | Inspección local del broker con el usuario `bank` |

## Arranque con Docker

Requiere Docker Desktop activo con Docker Compose. Desde la raíz del repositorio, en CMD:

```cmd
copy .env.example .env
docker compose config -q
docker compose up -d --build
docker compose ps
docker compose logs -f clientes cuentas
```

En Linux o macOS usa `cp .env.example .env`. Los valores de ejemplo sirven para pruebas locales. Si ya tienes un `.env`, conserva tus valores. MySQL y AMQP quedan accesibles dentro de la red de Compose. Los servicios reciben sus credenciales por variables de entorno.

MySQL ejecuta [BaseDatos.sql](BaseDatos.sql) cuando inicializa un volumen vacío. Incluye tres clientes, tres cuentas y dos movimientos de demostración. Los eventos demo ya tienen su proyección y están marcados como publicados. Las contraseñas de esos clientes son marcadores. Para comprobar RabbitMQ, crea un cliente nuevo por la API.

`docker compose down` detiene el entorno y conserva sus datos. `docker compose down -v` elimina los volúmenes y sus datos. Úsalo solo para reiniciar un entorno de demostración desechable.

## Endpoints

| Método y ruta | Operación |
| --- | --- |
| `POST /clientes`, `GET /clientes` | Crear y listar clientes |
| `GET /clientes/{clienteId}`, `PUT /clientes/{clienteId}`, `DELETE /clientes/{clienteId}` | Consultar, actualizar y desactivar |
| `POST /cuentas`, `GET /cuentas/{numeroCuenta}` | Crear y consultar cuentas |
| `PUT /cuentas/{numeroCuenta}/estado` | Cambiar el estado de una cuenta |
| `POST /movimientos`, `GET /movimientos/{id}`, `PATCH /movimientos/{id}` | Registrar, consultar y editar la descripción de un movimiento |
| `GET /reportes?clienteId=1&fechaInicio=2026-12-01&fechaFin=2026-12-03` | Consultar cuentas y movimientos del cliente por fechas |

Los depósitos se envían con valor positivo y los retiros con valor negativo. Un retiro sin fondos devuelve HTTP 409 con `detail` igual a `saldo no disponible`. El registro de un movimiento bloquea la fila de la cuenta y actualiza el saldo e inserta el movimiento en la misma transacción.

Clientes guarda el cambio y su evento en el outbox dentro de una transacción. Un publicador envía los eventos a RabbitMQ y marca los confirmados. Cuentas aplica las revisiones a una proyección local y la consulta al crear cuentas y generar reportes. La proyección se actualiza de forma asíncrona.

## Pruebas

### Postman y Karate

Importa [Bank-Test.postman_collection.json](Bank-Test.postman_collection.json) y ejecuta la colección en orden con ambos servicios levantados.

Cada microservicio contiene su propio módulo `karate/`. Usa Java 17 y ejecuta estos comandos desde la raíz en CMD:

| Suite | Requisitos | Comando |
| --- | --- | --- |
| Clientes | API de Clientes y MySQL | `clientes-personas-service\mvnw.cmd -f clientes-personas-service\karate\pom.xml test` |
| Cuentas y Movimientos | API de Cuentas, MySQL y un titular activo ya proyectado | `cuentas-movimientos-service\mvnw.cmd -f cuentas-movimientos-service\karate\pom.xml -Dtest=CuentasApiTest test` |
| Integración RabbitMQ | Ambos servicios, MySQL y RabbitMQ | `cuentas-movimientos-service\mvnw.cmd -f cuentas-movimientos-service\karate\pom.xml -Dtest=IntegracionApiTest test` |

Para ejecutar las dos suites de Cuentas juntas, omite `-Dtest`. En Linux o macOS usa `./servicio/mvnw` y rutas con `/`.

La suite de Cuentas usa por defecto al titular demo con ID `1` de una base creada desde cero. Para otra base, añade `-Dtitular.demo.id=ID` con el ID de un titular activo en la proyección. La suite de integración crea su propio cliente y espera a que Cuentas reciba el evento antes de abrir una cuenta.

Las URLs se pueden cambiar con `-Dclientes.url=http://localhost:8081` y `-Dcuentas.url=http://localhost:8082`. Los resultados quedan en `karate/target/surefire-reports` dentro de cada microservicio. Las suites generan identificadores únicos y dejan sus registros en la base de pruebas.

### Pruebas de los servicios

En CMD, desde la raíz:

```cmd
clientes-personas-service\mvnw.cmd -f clientes-personas-service\pom.xml test
cuentas-movimientos-service\mvnw.cmd -f cuentas-movimientos-service\pom.xml test
```

Para incluir las pruebas de contexto y la prueba de dos retiros concurrentes, exporta `MYSQL_TEST_URL`, `MYSQL_TEST_USER` y `MYSQL_TEST_PASSWORD` con una instancia MySQL de pruebas accesible desde tu terminal y con el esquema inicializado. Sin `MYSQL_TEST_URL`, las pruebas dependientes de MySQL se omiten. La prueba concurrente comprueba que solo un retiro se confirme cuando el saldo alcanza para uno.

### Arranque fuera de Docker

Con MySQL y RabbitMQ disponibles, configura `DB_URL`, `DB_USER`, `DB_PASSWORD`, `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER` y `RABBITMQ_PASSWORD` según tu entorno. Las contraseñas se proporcionan por variables de entorno. Ejecuta `mvnw.cmd spring-boot:run` en cada servicio desde terminales separadas.
