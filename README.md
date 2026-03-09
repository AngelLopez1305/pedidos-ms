
# Pedidos MS - Microservicio de Carga de Pedidos desde CSV

Microservicio desarrollado en **Java 21** con **Spring Boot 3.4.3** que expone un endpoint para cargar pedidos desde un archivo CSV, validarlos y persistirlos. Sigue los principios de **arquitectura hexagonal**, es **idempotente**, utiliza **procesamiento por lotes (batch)** y está preparado para ejecutarse localmente con **Docker Compose**.


## 👨‍💻 Autor
**Angel Stefano Huaccha López**  
[GitHub](https://https://github.com/AngelLopez1305) | [LinkedIn](https://linkedin.com/in/angelhuaccha) | [Correo](mailto:ahuacchalópez13@hotmail.com)

Desarrollado como parte de una prueba técnica para **Dinet**.

## Indice

- [Requisitos Previos](#requisitos-previos)
- [Tecnologías Principales](#tecnologías-principales)
- [Arquitectura Hexagonal](#arquitectura-hexagonal)
- [Estrategias Implementadas](#estrategias-implementadas)
  - [Idempotencia](#idempotencia)
  - [Procesamiento Batch](#procesamiento-batch)
- [Configuración y Ejecución Local](#configuración-y-ejecución-local)
  - [Con Docker Compose (recomendado)](#con-docker-compose-recomendado)
  - [Sin Docker (desarrollo)](#sin-docker-desarrollo)
- [Endpoints](#endpoints)
  - [POST /pedidos/cargar](#post-pedidoscargar)
- [Ejemplos de Archivos CSV](#ejemplos-de-archivos-csv)
  - [Archivo Válido](#archivo-válido)
  - [Archivo con Errores de Negocio](#archivo-con-errores-de-negocio)
  - [Archivo con Errores de Formato](#archivo-con-errores-de-formato)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Supuestos y Decisiones de Diseño](#supuestos-y-decisiones-de-diseño)
- [Límites Conocidos](#límites-conocidos)
- [Colección de Postman](#colección-de-postman)
- [Pruebas](#pruebas)
- [Licencia](#licencia)

## Requerimientos

- **Java 21** (para desarrollo sin Docker)
- **Docker** y **Docker Compose** (para ejecución con contenedores)
- **Maven** 3.9+ (para compilar localmente)
- **Git** (opcional)

## Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Java | 21 | Lenguaje base |
| Spring Boot | 3.4.3 | Framework principal |
| Spring Security OAuth2 | 6.4.3 | Validación JWT (Keycloak) |
| Spring Data JPA | 3.4.3 | Persistencia |
| PostgreSQL | 15 | Base de datos relacional |
| Flyway | 10.x | Migraciones de base de datos |
| OpenCSV | 5.9 | Parseo de archivos CSV |
| Testcontainers | 1.19.8 | Pruebas de integración |
| Lombok | 1.18.36 | Reducción de código boilerplate |
| SpringDoc OpenAPI | 2.6.0 | Documentación Swagger |
| Keycloak | 22.0.5 | Proveedor de identidad OAuth2 |
## Documentation


El proyecto sigue los principios de **arquitectura hexagonal** (puertos y adaptadores), con clara separación en capas:


📁 Estructura del Proyecto (Explicación)
src/main/java/com/prueba/pedidos_ms/
Esta es la raíz del código fuente de la aplicación. Está organizada en tres grandes capas que reflejan la arquitectura hexagonal: application, domain e infrastructure.

1. application/ – Capa de Aplicación
Contiene la lógica de orquestación de los casos de uso y los puertos que conectan el dominio con el exterior. No tiene dependencias de infraestructura.

dto/ – Objetos de transferencia de datos.
Aquí se definen las clases que representan los resultados de los casos de uso, como CargaResultado y ErrorDetalle. Son inmutables (normalmente records) y se usan para devolver información estructurada a los adaptadores de entrada.

exception/ – Excepciones específicas de la aplicación.
Por ejemplo: IdempotenciaException, ClienteNoEncontradoException, FechaInvalidaException, etc. Estas excepciones se lanzan desde los casos de uso y son manejadas por el adaptador de entrada o el manejador global.

port/ – Puertos de la arquitectura hexagonal.
Se dividen en dos subpaquetes:

input/: Interfaces que definen los casos de uso. Por ejemplo, CargarPedidosUseCase declara el método ejecutar para procesar un archivo CSV.

output/: Interfaces que la aplicación necesita para comunicarse con el exterior. Ejemplos: ClienteRepository, ZonaRepository, PedidoRepository, IdempotenciaRepository y CsvParserPort. Estas interfaces serán implementadas por adaptadores en la capa de infraestructura.

service/ – Implementación de los casos de uso.
Clases como CargarPedidosService orquestan la lógica: validan idempotencia, invocan al parser CSV, validan reglas de negocio (usando servicios de dominio y repositorios), persisten en lotes y construyen la respuesta.

2. domain/ – Capa de Dominio
Es el núcleo de la aplicación. Contiene las entidades y la lógica de negocio pura, sin dependencias de frameworks ni bases de datos.

exception/ – Excepciones de dominio.
Por ejemplo, DomainException como base, aunque en este proyecto las excepciones específicas de negocio (como ClienteNoEncontradoException) se han ubicado en application.exception por simplicidad. En una arquitectura más estricta, podrían ir aquí.

model/ – Entidades y objetos de valor del negocio.
Incluye:

Pedido: entidad principal con atributos como numeroPedido, clienteId, fechaEntrega, estado, zonaEntrega, requiereRefrigeracion.

Cliente: con id y activo.

Zona: con id y soporteRefrigeracion.

CargaIdempotencia: para gestionar la idempotencia.

EstadoPedido: enum con los valores PENDIENTE, CONFIRMADO, ENTREGADO.

service/ – Servicios de dominio.
Clases que contienen lógica de negocio que no pertenece a una sola entidad. Por ejemplo, ValidadorPedido con métodos estáticos para validar formato de número de pedido, estado, fecha (sin acceso a BD). Las validaciones que requieren acceso a datos (como existencia de cliente) se realizan en la capa de aplicación.

3. infrastructure/ – Capa de Infraestructura
Contiene los adaptadores concretos que implementan los puertos definidos en application, así como configuraciones y componentes técnicos.

adapter/ – Adaptadores que conectan la aplicación con el mundo exterior.

input/ – Adaptadores de entrada (cómo recibe peticiones la aplicación).

REST/ – Controladores REST. Aquí está PedidoController, que expone el endpoint POST /pedidos/cargar. También incluye los DTOs de respuesta específicos de la API, como CargaPedidosResponse.

output/ – Adaptadores de salida (implementaciones de los puertos de salida).

CSV/ – Adaptador para parsear archivos CSV. Contiene CsvParserAdapter, que implementa CsvParserPort usando OpenCSV. Este adaptador convierte el archivo en una lista de objetos Pedido y acumula errores de formato.

jpa/ – Adaptadores JPA para persistencia.

entity/: Entidades JPA que mapean las tablas de PostgreSQL (ClienteEntity, ZonaEntity, PedidoEntity, CargaIdempotenciaEntity).

repository/: Repositorios Spring Data JPA (interfaces que extienden JpaRepository).

mapper/: Clases para convertir entre entidades JPA y modelos de dominio (ClienteMapper, ZonaMapper, PedidoMapper, IdempotenciaMapper).

implement/ (o directamente en jpa/): Implementaciones concretas de los puertos de salida, como ClienteJpaAdapter, que usan los repositorios y mappers para acceder a la BD.

config/ – Configuraciones de Spring.
Aquí se definen beans y configuraciones generales:

SecurityConfig: configuración de seguridad OAuth2 (rutas públicas y protegidas, servidor de recursos JWT).

OpenAPIConfig: configuración de Swagger/OpenAPI.

BatchConfig: configuración del tamaño de lote (lectura de propiedades).

ApplicationConfig: otros beans (como ObjectMapper si es necesario).

exception/ – Manejador global de excepciones.
Contiene GlobalExceptionHandler (anotado con @RestControllerAdvice) que captura excepciones lanzadas en los controladores y devuelve respuestas con formato estandarizado (código, mensaje, detalles, correlationId, timestamp).

security/ – Componentes de seguridad adicionales.
Por ejemplo, JwtAuthenticationConverter para personalizar la extracción de authorities del JWT, o filtros personalizados. Si no se usan, esta carpeta puede omitirse o dejarse vacía.


## Estrategias Implementadas

Idempotencia
- Se exige el header **`Idempotency-Key`** en todas las peticiones `POST /pedidos/cargar`.
- Se calcula el **hash SHA-256** del archivo recibido.
- Se persiste la relación `(idempotencyKey, archivoHash)` en la tabla `cargas_idempotencia`.
- Si se recibe la misma clave con un archivo diferente → `409 Conflict`.
- Si se recibe la misma clave con el mismo archivo → se omite el procesamiento (respuesta vacía con código 200).

Procesamiento Batch
- Los pedidos válidos se persisten en **lotes** configurables mediante la propiedad `batch.size` (por defecto 500).
- Esto optimiza las inserciones y reduce la carga en la base de datos.
- El tamaño de lote puede ajustarse vía variable de entorno `BATCH_SIZE` o en `application.properties`.
## Con Docker Compose (recomendado)


Clona el repositorio y accede a la carpeta:

```bash
    git clone <url-del-repositorio>
    cd pedidos-ms
```

Asegúrate de que los siguientes archivos existan en la raíz:

- docker-compose.yml

- Dockerfile

- postgres-init/init.sql (crea la base de datos keycloak)

- realm-export.json (configuración del realm de Keycloak)

Si no los tienes, puedes crearlos con los contenidos proporcionados en la documentación.

Levanta los contenedores:

```bash
    docker-compose up --build
```

Esto iniciará:

- PostgreSQL en localhost:5432

- Keycloak en localhost:8081 (usuario admin / admin)

- Aplicación en localhost:8080

La primera vez puede tardar unos minutos mientras se descargan las imágenes y se compila la aplicación.

Verifica que todos los servicios estén saludables:

```bash
    docker ps
```

Deberías ver los tres contenedores en estado Up (y healthy para PostgreSQL).

Obtén un token JWT de Keycloak:

```bash
    curl -X POST http://localhost:8081/realms/pedidos-realm/protocol/openid-connect/token \
        -d "client_id=pedidos-client" \
        -d "username=testuser" \
        -d "password=testpass" \
        -d "grant_type=password"
```

La respuesta incluirá un campo access_token. Cópialo (sin comillas).

Prueba el endpoint con un archivo CSV:

```bash
    curl -X POST http://localhost:8080/pedidos/cargar \
        -H "Authorization: Bearer <TOKEN>" \
        -H "Idempotency-Key: 12345" \
        -F "file=@ruta/al/archivo.csv"
```

Reemplaza <TOKEN> por el token obtenido y ruta/al/archivo.csv por la ubicación real de tu archivo CSV.

## Sin Docker (desarrollo local)
Asegúrate de tener PostgreSQL y Keycloak instalados y corriendo localmente, o configura los servicios en la nube.

Configura las propiedades de conexión en src/main/resources/application.properties:

```bash
    properties
    spring.datasource.url=jdbc:postgresql://localhost:5432/pedidos
    spring.datasource.username=postgres
    spring.datasource.password=postgres
    spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8081/realms/pedidos-realm
    
```
Compila y ejecuta la aplicación:

```bash
    mvn clean spring-boot:run
    La aplicación estará disponible en http://localhost:8080.
```


Obtén un token (igual que en el paso 5 de Docker) y prueba el endpoint con el mismo comando curl o con Postman.

Detener los contenedores

```bash

    docker-compose down

```

Para eliminar también los volúmenes (bases de datos):

```bash
docker-compose down -v
```

### Variables de entorno importantes (para Docker)

Variable	Descripción	Valor por defecto
```bash
SPRING_DATASOURCE_URL	URL de la base de datos	jdbc:postgresql://postgres:5432/pedidos
SPRING_DATASOURCE_USERNAME	Usuario de BD	postgres
SPRING_DATASOURCE_PASSWORD	Contraseña de BD	postgres
SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI	URI del issuer JWT	http://keycloak:8081/realms/pedidos-realm
BATCH_SIZE	Tamaño de lote para inserción	500
```

Notas importantes
- Los tokens de Keycloak expiran después de 5 minutos. Si obtienes un 401, genera uno nuevo.

- Asegúrate de que el archivo CSV tenga la codificación UTF-8 sin BOM y el formato correcto.

- El endpoint está protegido, por lo que siempre debes incluir el token en el header Authorization: Bearer <token>.
## Endpoints

#### Obtener token JWT (Keycloak)

```http
  POST /realms/pedidos-realm/protocol/openid-connect/token
```

| Parameter | Type     | Description                |
| :-------- | :------- | :------------------------- |
|client_id	|string |	Requerido. Cliente de Keycloak (pedidos-client)|
|username | string | Requerido. Usuario (testuser) |
|password | string | Requerido. Contraseña (testpass)|
|grant_type | string | Requerido. Tipo de concesión (password) |


#### Cargar pedidos desde CSV

```http
  POST /pedidos/cargar
```

#### Headers

| Header | Tipo     | Description                       |
| :-------- | :------- | :-------------------------------- |
|Authorization	|string |	Requerido. Token JWT en formato Bearer <token> |
|Idempotency-Key | string | Requerido. Clave única para idempotencia (ej. UUID) |

Reemplaza <tu_token> con el token obtenido en el paso anterior.

#### Body

- En la pestaña Body, selecciona form-data.

- Agrega una nueva clave con nombre file.

- En la columna de la derecha, cambia el tipo de Text a File (aparecerá un botón "Select Files").

- Haz clic en "Select Files" y elige tu archivo CSV.

#### Enviar la petición

Haz clic en Send. La respuesta debería ser un JSON con el resumen de la carga, similar a:

```bash
    {
        "totalProcesados": 10,
        "guardados": 8,
        "conError": 2,
        "errores": [...],
        "erroresAgrupados": {...}
    }
```

Si todo funciona correctamente, el código de estado HTTP será 200 OK.

#### Posibles errores y soluciones


|Error	| Causa probable |	Solución |
| :-------- | :------- | :-------------------------------- |
| 401 | Unauthorized	| Token inválido, expirado o mal formateado	Obtén un nuevo token y verifica el header Authorization.|
|400 |Bad Request|	Archivo vacío, extensión no CSV, o falta el header Idempotency-Key	Revisa el archivo y los headers.|
|409 Conflict |	La misma Idempotency-Key con otro archivo |	Cambia el valor de la clave.|
|500 Internal Server Error	|Error en el servidor (log de la app)	|Revisa los logs con docker-compose logs app.|


## Ejemplo CSV 

### Archivo CSV Válido
```csv
    numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
    P001,CLI-123,2025-08-10,PENDIENTE,ZONA1,true
    P002,CLI-456,2025-08-12,CONFIRMADO,ZONA2,false
```

### Archivo CSV con Errores de Negocio
```csv
    numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
    P003,CLI-999,2025-08-10,PENDIENTE,ZONA1,true
    P004,CLI-123,2020-01-01,PENDIENTE,ZONA1,false
    P005,CLI-456,2025-08-12,INVALIDO,ZONA2,true
    P006,CLI-789,2025-08-15,ENTREGADO,ZONA99,false
    P007,CLI-123,2025-08-10,PENDIENTE,ZONA2,true
    P001,CLI-123,2025-08-10,PENDIENTE,ZONA1,true
```

### Archivo con Errores de Formato
```csv
    numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
    P008,CLI-123,2025/08/10,PENDIENTE,ZONA1,true
    P009,CLI-456,2025-08-12,CONFIRMADO,ZONA2,si
    P010,CLI-789,2025-08-15,ENTREGADO,ZONA3,false
    ,CLI-123,2025-08-10,PENDIENTE,ZONA1,true
    P011,CLI-123,2025-08-10,PENDIENTE,ZONA1
    P012,CLI-123,2025-08-10,PENDIENTE,ZONA1,true,extra
```


## Documentacion

Archivos en la raíz del proyecto
- .dockerignore: Indica a Docker qué archivos y carpetas deben ser excluidos al construir la imagen, evitando copiar elementos innecesarios (como target/, .git, etc.) y optimizando el proceso de construcción.

- .gitignore: Especifica los archivos y directorios que Git debe ignorar, como los generados por el IDE, los archivos compilados (target/), y archivos de configuración local, manteniendo el repositorio limpio.

- docker-compose.yml: Define y configura los servicios necesarios para ejecutar la aplicación de forma orquestada: PostgreSQL, Keycloak y la propia aplicación Spring Boot. Incluye variables de entorno, volúmenes, redes y dependencias entre servicios.

- Dockerfile: Contiene las instrucciones para construir la imagen Docker de la aplicación Spring Boot. Utiliza un multi-stage build para compilar el código con Maven y luego crear una imagen ligera con el JAR resultante.

- pom.xml: Archivo de configuración de Maven que gestiona las dependencias, plugins y propiedades del proyecto. Define las versiones de Spring Boot, Java, y librerías como OpenCSV, Testcontainers, etc.

- postgres-init/init.sql: Script SQL que se ejecuta al inicializar el contenedor de PostgreSQL por primera vez. Crea la base de datos adicional keycloak necesaria para el servicio de identidad.

- realm-export.json: Archivo de exportación de Keycloak que contiene la configuración del realm pedidos-realm, incluyendo el cliente pedidos-client y el usuario de prueba testuser. Se importa automáticamente al arrancar Keycloak gracias al comando --import-realm.

- samples/: Directorio que contiene archivos CSV de ejemplo para probar el microservicio:

    - pedidos_correcto.csv: Archivo con datos válidos que deberían procesarse sin errores.
    - pedidos_errores_negocio.csv: Archivo con líneas que violan reglas de negocio (cliente inexistente, fecha pasada, estado inválido, etc.).
    - pedidos_errores_formato.csv: Archivo con errores de formato (fecha mal formada, booleanos incorrectos, columnas faltantes o extras).


#### Directorio src/ (código fuente)
La estructura sigue los principios de la arquitectura hexagonal, separando claramente las capas de aplicación, dominio e infraestructura.

src/main/java/com/prueba/pedidos_ms/
- PedidosMsApplication.java: Clase principal que arranca la aplicación Spring Boot. Contiene el método main y está anotada con @SpringBootApplication. Además, incluye @ConfigurationPropertiesScan para habilitar el escaneo de clases de configuración si se usan.

- application/: Capa de aplicación. Contiene los casos de uso (servicios de aplicación), los puertos de entrada y salida (interfaces) y los DTOs utilizados para devolver resultados. Aquí reside la lógica de orquestación, como CargarPedidosService.

- domain/: Capa de dominio. Alberga las entidades del negocio (Pedido, Cliente, Zona, CargaIdempotencia), el enum EstadoPedido, las excepciones de dominio y servicios de dominio como ValidadorPedido (con reglas de negocio puras).

    - infrastructure/: Capa de infraestructura. Implementa los adaptadores concretos:

    - adapter/input/REST/: Controladores REST (PedidoController) y DTOs de respuesta.

    - adapter/output/CSV/: Adaptador para parseo de CSV usando OpenCSV.

    - adapter/output/jpa/: Adaptadores JPA con entidades, repositorios, mappers y las implementaciones de los puertos de salida (ClienteJpaAdapter, etc.).

    - config/: Clases de configuración de Spring (seguridad, OpenAPI, batch, etc.).

    - exception/: Manejador global de excepciones (GlobalExceptionHandler).

    - security/: Componentes adicionales de seguridad (si los hubiera).

src/main/resources/

- application.properties: Archivo de configuración principal de Spring Boot. Define propiedades de conexión a la base de datos, JPA, Flyway, seguridad OAuth2 (issuer-uri), tamaño de archivos multipart y tamaño de lote. Utiliza variables de entorno para facilitar la ejecución en Docker.

- db/migration/: Directorio que contiene los scripts de migración de Flyway, ejecutados en orden numérico:

    - V1__create_clientes.sql: Crea la tabla clientes.

    - V2__create_zonas.sql: Crea la tabla zonas.

    - V3__create_pedidos.sql: Crea la tabla pedidos con sus restricciones e índices.

    - V4__create_cargas_idempotencia.sql: Crea la tabla cargas_idempotencia para gestionar la idempotencia.

    - V5__insert_test_data.sql: Inserta datos de prueba en clientes y zonas (clientes activos/inactivos y zonas con soporte de refrigeración).

- samples/: Copia de los archivos CSV de ejemplo para que estén disponibles dentro del classpath, aunque normalmente se usan los de la raíz. Se incluyen por conveniencia.

src/test/
- Contiene las pruebas unitarias y de integración. La estructura de paquetes replica la de main, con pruebas para servicios de dominio, adaptadores JPA (usando Testcontainers), controladores REST (con @WebMvcTest y mocks) y el servicio de aplicación. Se utilizan JUnit 5, Mockito y Testcontainers para garantizar la calidad y cobertura del código.

Esta organización modular facilita el mantenimiento, la escalabilidad y la comprensión del proyecto, alineándose con las mejores prácticas de desarrollo y con los requisitos de la prueba técnica.## Lecciones Aprendidas

### Supuestos y Decisiones de Diseño

- **Base de datos**: Se utilizó PostgreSQL con Flyway para versionamiento. Los nombres de tablas y columnas siguen `snake_case` según especificación.
- **Cliente y zona**: Se asume que existen previamente en la base de datos. Se insertan datos de prueba mediante la migración `V5__insert_test_data.sql`.
- **Zona horaria**: Todas las validaciones de fecha se realizan con la zona `America/Lima` para cumplir con el requisito de negocio.
- **Idempotencia**: Se implementó mediante una tabla `cargas_idempotencia` y hash SHA-256. Se exige el header `Idempotency-Key` en todas las peticiones.
- **Seguridad**: Se integró Keycloak como issuer OAuth2. El cliente `pedidos-client` es público y soporta el flujo de contraseña (`password grant`) para facilitar las pruebas.
- **Manejo de errores de parseo**: El adaptador CSV acumula errores línea por línea y lanza una excepción con todos ellos, permitiendo que el servicio de aplicación los procese sin detener la carga.
- **Procesamiento por lotes**: El guardado se realiza en lotes configurables (por defecto 500) para optimizar el rendimiento con volúmenes de hasta 1000 registros.
- **Separación de responsabilidades**: Se siguió estrictamente la arquitectura hexagonal para mantener el dominio aislado de la infraestructura y facilitar las pruebas.
## Preguntas Frecuentes (FAQ)

- #### ¿Cuál es el tamaño máximo de archivo permitido?
El límite es de **10 MB**, configurable mediante `spring.servlet.multipart.max-file-size` en `application.properties`.

- #### ¿Cuántos registros puede procesar por carga?
El sistema ha sido probado con hasta **1000 líneas**. Para volúmenes mayores, se recomienda ajustar el `batch.size` y monitorear el uso de memoria.

- #### ¿Qué pasa si el cliente no existe o está inactivo?
Se rechaza el pedido y se reporta un error de tipo `CLIENTE_NO_ENCONTRADO` o `CLIENTE_INACTIVO` en la respuesta.

- #### ¿Cómo se maneja la zona horaria?
Todas las fechas se validan contra la zona `America/Lima`. La persistencia utiliza `LocalDate` sin hora.

- #### ¿Por qué obtengo un error 409 Conflict?
Indica que el header `Idempotency-Key` ya fue utilizado con un archivo diferente. Debes usar una clave única para cada archivo.

- #### ¿Qué debo hacer si el token JWT expira?
Los tokens de Keycloak tienen una validez de 5 minutos. Si obtienes un `401 Unauthorized`, genera un nuevo token con el mismo usuario y cliente.

- #### ¿Puedo usar este microservicio en producción?
La configuración actual es para pruebas. Para producción, debes ajustar las credenciales de Keycloak, la seguridad de la base de datos y posiblemente escalar los contenedores.

## Documentacion

Archivos en la raíz del proyecto
- .dockerignore: Indica a Docker qué archivos y carpetas deben ser excluidos al construir la imagen, evitando copiar elementos innecesarios (como target/, .git, etc.) y optimizando el proceso de construcción.

- .gitignore: Especifica los archivos y directorios que Git debe ignorar, como los generados por el IDE, los archivos compilados (target/), y archivos de configuración local, manteniendo el repositorio limpio.

- docker-compose.yml: Define y configura los servicios necesarios para ejecutar la aplicación de forma orquestada: PostgreSQL, Keycloak y la propia aplicación Spring Boot. Incluye variables de entorno, volúmenes, redes y dependencias entre servicios.

- Dockerfile: Contiene las instrucciones para construir la imagen Docker de la aplicación Spring Boot. Utiliza un multi-stage build para compilar el código con Maven y luego crear una imagen ligera con el JAR resultante.

- pom.xml: Archivo de configuración de Maven que gestiona las dependencias, plugins y propiedades del proyecto. Define las versiones de Spring Boot, Java, y librerías como OpenCSV, Testcontainers, etc.

- postgres-init/init.sql: Script SQL que se ejecuta al inicializar el contenedor de PostgreSQL por primera vez. Crea la base de datos adicional keycloak necesaria para el servicio de identidad.

- realm-export.json: Archivo de exportación de Keycloak que contiene la configuración del realm pedidos-realm, incluyendo el cliente pedidos-client y el usuario de prueba testuser. Se importa automáticamente al arrancar Keycloak gracias al comando --import-realm.

- samples/: Directorio que contiene archivos CSV de ejemplo para probar el microservicio:

    - pedidos_correcto.csv: Archivo con datos válidos que deberían procesarse sin errores.
    - pedidos_errores_negocio.csv: Archivo con líneas que violan reglas de negocio (cliente inexistente, fecha pasada, estado inválido, etc.).
    - pedidos_errores_formato.csv: Archivo con errores de formato (fecha mal formada, booleanos incorrectos, columnas faltantes o extras).


#### Directorio src/ (código fuente)
La estructura sigue los principios de la arquitectura hexagonal, separando claramente las capas de aplicación, dominio e infraestructura.

src/main/java/com/prueba/pedidos_ms/
- PedidosMsApplication.java: Clase principal que arranca la aplicación Spring Boot. Contiene el método main y está anotada con @SpringBootApplication. Además, incluye @ConfigurationPropertiesScan para habilitar el escaneo de clases de configuración si se usan.

- application/: Capa de aplicación. Contiene los casos de uso (servicios de aplicación), los puertos de entrada y salida (interfaces) y los DTOs utilizados para devolver resultados. Aquí reside la lógica de orquestación, como CargarPedidosService.

- domain/: Capa de dominio. Alberga las entidades del negocio (Pedido, Cliente, Zona, CargaIdempotencia), el enum EstadoPedido, las excepciones de dominio y servicios de dominio como ValidadorPedido (con reglas de negocio puras).

    - infrastructure/: Capa de infraestructura. Implementa los adaptadores concretos:

    - adapter/input/REST/: Controladores REST (PedidoController) y DTOs de respuesta.

    - adapter/output/CSV/: Adaptador para parseo de CSV usando OpenCSV.

    - adapter/output/jpa/: Adaptadores JPA con entidades, repositorios, mappers y las implementaciones de los puertos de salida (ClienteJpaAdapter, etc.).

    - config/: Clases de configuración de Spring (seguridad, OpenAPI, batch, etc.).

    - exception/: Manejador global de excepciones (GlobalExceptionHandler).

    - security/: Componentes adicionales de seguridad (si los hubiera).

src/main/resources/

- application.properties: Archivo de configuración principal de Spring Boot. Define propiedades de conexión a la base de datos, JPA, Flyway, seguridad OAuth2 (issuer-uri), tamaño de archivos multipart y tamaño de lote. Utiliza variables de entorno para facilitar la ejecución en Docker.

- db/migration/: Directorio que contiene los scripts de migración de Flyway, ejecutados en orden numérico:

    - V1__create_clientes.sql: Crea la tabla clientes.

    - V2__create_zonas.sql: Crea la tabla zonas.

    - V3__create_pedidos.sql: Crea la tabla pedidos con sus restricciones e índices.

    - V4__create_cargas_idempotencia.sql: Crea la tabla cargas_idempotencia para gestionar la idempotencia.

    - V5__insert_test_data.sql: Inserta datos de prueba en clientes y zonas (clientes activos/inactivos y zonas con soporte de refrigeración).

- samples/: Copia de los archivos CSV de ejemplo para que estén disponibles dentro del classpath, aunque normalmente se usan los de la raíz. Se incluyen por conveniencia.

src/test/
- Contiene las pruebas unitarias y de integración. La estructura de paquetes replica la de main, con pruebas para servicios de dominio, adaptadores JPA (usando Testcontainers), controladores REST (con @WebMvcTest y mocks) y el servicio de aplicación. Se utilizan JUnit 5, Mockito y Testcontainers para garantizar la calidad y cobertura del código.

Esta organización modular facilita el mantenimiento, la escalabilidad y la comprensión del proyecto, alineándose con las mejores prácticas de desarrollo y con los requisitos de la prueba técnica.
## Documentación de Postman

Se incluye una colección de Postman lista para importar y probar los endpoints.

#### Importar la Colección
1. Abre Postman.
2. Haz clic en **Import** (esquina superior izquierda).
3. Selecciona el archivo `pedidos-ms.postman_collection.json` ubicado en la carpeta [`/postman`](/postman) del proyecto.
4. La colección aparecerá en el panel izquierdo.

#### Contenido de la Colección
- **Obtener Token**: Solicitud `POST` a Keycloak para obtener un JWT.
- **Cargar Pedidos**: Solicitud `POST` al endpoint `/pedidos/cargar` con un archivo CSV de ejemplo.

#### Variables de Entorno (opcional)
Puedes definir variables de entorno en Postman para simplificar las pruebas:
- `base_url`: `http://localhost:8080`
- `keycloak_url`: `http://localhost:8081`
- `token`: (se actualiza automáticamente si usas scripts de prueba)

#### Uso
1. Primero ejecuta la solicitud "Obtener Token" para generar un token válido.
2. Luego, en la solicitud "Cargar Pedidos", ajusta el archivo CSV según tu necesidad y envíala.
3. La respuesta mostrará el resumen de la carga.

**Nota:** Asegúrate de que los servicios (PostgreSQL, Keycloak y la aplicación) estén corriendo antes de usar la colección.## Ejecutando Pruebas

El proyecto incluye pruebas unitarias y de integración para garantizar la calidad del código.

- #### Pruebas Unitarias
Cubren la lógica de dominio y servicios de aplicación. Se ejecutan sin necesidad de infraestructura externa.

- #### Pruebas de Integración
Utilizan **Testcontainers** para levantar una base de datos PostgreSQL real en un contenedor Docker y probar los adaptadores JPA.

- #### Ejecutar todas las pruebas
Desde la raíz del proyecto, ejecuta:

```bash
    mvn clean test
```

- #### Ver reporte de cobertura (opcional)

Si se configura JaCoCo, puedes generar el reporte con:

```bash
    mvn clean test jacoco:report
```

El reporte estará en target/site/jacoco/index.html.

- #### Pruebas destacadas

    - domainServiceTest: Valida las reglas de negocio de fecha, estado y número de pedido.

    - cargarPedidoServiceTest: Prueba el caso de uso con mocks de repositorios.

    - clienteJpaAdapterTest: Verifica la integración con PostgreSQL usando Testcontainers.





## Licencia

Este proyecto es solo con fines de evaluación técnica. Todos los derechos reservados.

**Autor:** Angel Stefano Huaccha López
**Contacto:**[Correo](mailto:ahuacchalópez13@hotmail.com)
**GitHub:** [@tugithub](https://https://github.com/AngelLopez1305)  