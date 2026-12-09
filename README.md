# API REST de gestión de proyectos

API REST desarrollada en Java con Spring Boot para gestionar proyectos de desarrollo de software, sus estados, las tecnologías utilizadas y los desarrolladores participantes.

La aplicación permite crear, consultar, actualizar y eliminar proyectos, mantener sus relaciones y realizar consultas adicionales por estado o por participación de desarrolladores. Se han implementado **los 9 endpoints obligatorios y los 3 endpoints extra del enunciado**, sin añadir otras rutas.

## 1. Tecnologías y requisitos

- **Java 17** (versión objetivo configurada en Maven; es posible utilizar un JDK compatible posterior).
- **Spring Boot 4.1.1**, Spring Web MVC, Spring Data JPA y Hibernate.
- **MySQL 8** y MySQL Connector/J.
- **Maven Wrapper**, Lombok y Swagger/OpenAPI (springdoc).
- Git y GitFlow para el control de versiones.

Para ejecutar el proyecto se necesita un JDK compatible, MySQL en funcionamiento y acceso a Internet en el primer arranque para descargar las dependencias de Maven.

## 2. Instalación, base de datos y arranque

### 2.1. Descargar el proyecto

```bash
git clone https://github.com/GuillermoRubio02/ApiProyecto.git
cd ApiProyecto
```

> **Importante:** durante el desarrollo, la versión completa está en la rama `develop`. Antes de fusionar la versión final con `main`, se debe ejecutar `git switch develop` tras clonar el repositorio.

### 2.2. Crear la base de datos

1. Iniciar el servidor MySQL local (puerto **3306**).
2. Abrir **MySQL Workbench** y ejecutar `database/proyectos_schema.sql`.
3. El script crea, si todavía no existen, la base de datos **`proyectosdb`** y sus seis tablas, con claves primarias y foráneas.

El archivo **solo contiene el esquema**, no datos de ejemplo. Como el enunciado no incluye un endpoint para crear estados, se debe insertar al menos uno antes de crear proyectos. Por ejemplo, **solo si todavía no existe**:

```sql
USE proyectosdb;
INSERT INTO status (status_name) VALUES ('En desarrollo');
SELECT * FROM status;
```

Se debe utilizar el **`status_id` real** obtenido en la consulta. Las tecnologías, los desarrolladores y los proyectos se pueden crear después mediante los endpoints POST incluidos en el enunciado.

### 2.3. Configurar las credenciales

Crear un archivo **`.env`** en la raíz del proyecto (junto a `pom.xml`):

```properties
DB_USERNAME=root
DB_PASSWORD=tu_contraseña_mysql
```

El archivo `src/main/resources/application.yaml` toma de estas variables las credenciales y conecta con `jdbc:mysql://localhost:3306/proyectosdb?serverTimezone=UTC`. La propiedad `spring.jpa.hibernate.ddl-auto` está establecida en `none`: **Hibernate no crea ni actualiza las tablas**; hay que ejecutar previamente el script SQL.

`.env` está excluido mediante `.gitignore` para no publicar contraseñas.

### 2.4. Arrancar y probar la API

Desde la carpeta del proyecto, en Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación se ejecuta en `http://localhost:8080`. La interfaz de documentación y pruebas está disponible en:

**http://localhost:8080/swagger-ui/index.html**

Para ejecutar las pruebas automáticas configuradas:

```powershell
.\mvnw.cmd clean test
```

## 3. Modelo de datos

La base de datos está formada por **cuatro tablas principales** (`status`, `projects`, `technologies` y `developers`) y **dos tablas intermedias** para las relaciones muchos a muchos.

### 3.1. Diagrama entidad-relación

```mermaid
erDiagram
    status ||--o{ projects : "clasifica"
    projects ||--o{ technologies_used_in_projects : "incluye"
    technologies ||--o{ technologies_used_in_projects : "se utiliza en"
    projects ||--o{ developers_worked_on_projects : "incluye"
    developers ||--o{ developers_worked_on_projects : "participa en"

    status {
        int status_id PK
        varchar status_name
    }
    projects {
        int project_id PK
        varchar project_name
        longtext description
        date start_date
        date end_date
        varchar repository_url
        varchar demo_url
        varchar picture
        int status_id FK
    }
    technologies {
        int tech_id PK
        varchar tech_name
    }
    developers {
        int dev_id PK
        varchar dev_name
        varchar dev_surname
        varchar email
        varchar linkedin_url
        varchar github_url
    }
    technologies_used_in_projects {
        int technologies_tech_id PK, FK
        int projects_project_id PK, FK
    }
    developers_worked_on_projects {
        int developers_dev_id PK, FK
        int projects_project_id PK, FK
    }
```

### 3.2. Explicación de las relaciones

- **Status → Project (1:N):** un estado puede corresponder a varios proyectos; cada proyecto tiene un único estado. Se representa con `@ManyToOne` en `Project` y la clave foránea `projects.status_id`. Aunque la columna de MySQL permite `NULL`, la API exige un estado al crear o actualizar un proyecto.
- **Project ↔ Technology (N:M):** un proyecto puede utilizar varias tecnologías y una tecnología puede aparecer en varios proyectos. Se representa mediante `@ManyToMany` y `technologies_used_in_projects`.
- **Project ↔ Developer (N:M):** un proyecto puede tener varios desarrolladores y un desarrollador puede participar en distintos proyectos. Se representa mediante `@ManyToMany` y `developers_worked_on_projects`.

Las tablas intermedias tienen **claves primarias compuestas**, formadas por ambos identificadores, para evitar que se repita exactamente una misma asociación. No se han creado entidades JPA independientes para esas tablas: las gestiona la entidad `Project` mediante `@JoinTable`.

## 4. Endpoints

La ruta base es `/api/v1`. La tabla incluye **método, ruta, descripción, ejemplo de petición, ejemplo de respuesta y códigos HTTP**, tal como se solicita. Los JSON breves de las celdas muestran los campos más relevantes; se incluyen ejemplos completos a continuación. Los ID son ilustrativos y dependen de los registros de cada base de datos.

### 4.1. Nueve endpoints obligatorios

| Método | Ruta | Descripción | Ejemplo de petición | Ejemplo de respuesta | Códigos HTTP |
|---|---|---|---|---|---|
| GET | `/api/v1/projects` | Lista proyectos con estado, tecnologías y desarrolladores. | `GET /api/v1/projects` | `[{"id":2,"name":"GameDex"}]` | `200` |
| GET | `/api/v1/projects/{word}` | Busca proyectos por parte del nombre, sin diferenciar mayúsculas. | `GET /api/v1/projects/Game` | `[{"id":2,"name":"GameDex"}]` | `200` |
| POST | `/api/v1/projects` | Crea un proyecto y establece sus relaciones. | `{"name":"GameDex","status":{"id":1},"technologies":[{"id":3}],"developers":[{"id":2}]}` | `{"id":2,"name":"GameDex"}` | `201`, `400`, `404` |
| PUT | `/api/v1/projects/{id}` | Sustituye los datos y relaciones de un proyecto existente. | `PUT /api/v1/projects/2` + JSON del proyecto actualizado | `{"id":2,"name":"GameDex actualizado"}` | `200`, `400`, `404` |
| DELETE | `/api/v1/projects/{id}` | Elimina un proyecto y sus asociaciones. | `DELETE /api/v1/projects/2` | Sin cuerpo de respuesta | `204`, `404` |
| POST | `/api/v1/developers` | Crea un desarrollador. | `{"name":"Ana","surname":"Lopez","email":"ana@example.com"}` | `{"id":2,"name":"Ana","surname":"Lopez"}` | `201` |
| DELETE | `/api/v1/developers/{id}` | Elimina un desarrollador si no está vinculado a proyectos. | `DELETE /api/v1/developers/3` | Sin cuerpo de respuesta | `204`, `404`, `409` |
| POST | `/api/v1/technologies` | Crea una tecnología. | `{"name":"Spring Boot"}` | `{"id":3,"name":"Spring Boot"}` | `201` |
| DELETE | `/api/v1/technologies/{id}` | Elimina una tecnología si no está vinculada a proyectos. | `DELETE /api/v1/technologies/3` | Sin cuerpo de respuesta | `204`, `404`, `409` |

### 4.2. Tres endpoints adicionales

| Método | Ruta | Descripción | Ejemplo de petición | Ejemplo de respuesta | Códigos HTTP |
|---|---|---|---|---|---|
| GET | `/api/v1/projects/status/{statusId}` | Obtiene proyectos que tienen el estado indicado. | `GET /api/v1/projects/status/1` | `[{"id":2,"name":"GameDex"}]` | `200`, `404` |
| POST | `/api/v1/projects/{projectId}/developers/{devId}` | Asocia un desarrollador existente a un proyecto sin duplicarlo. | `POST /api/v1/projects/2/developers/3` | `{"id":2,"name":"GameDex","developers":[{"id":2},{"id":3}]}` | `200`, `404` |
| GET | `/api/v1/developers/ranking` | Ordena los desarrolladores por cantidad de proyectos, de mayor a menor. | `GET /api/v1/developers/ranking` | `[{"id":2,"name":"Ana","surname":"Lopez","totalProjects":1}]` | `200` |

### 4.3. Ejemplo completo: crear un proyecto

**Petición:** `POST /api/v1/projects`

```json
{
  "name": "GameDex",
  "description": "Aplicación para gestionar una biblioteca de videojuegos",
  "startDate": "2026-12-01",
  "endDate": "2027-06-30",
  "repositoryUrl": "https://github.com/GuillermoRubio02/GameDex",
  "demoUrl": null,
  "picture": null,
  "status": { "id": 1 },
  "technologies": [{ "id": 3 }],
  "developers": [{ "id": 2 }]
}
```

**Respuesta ilustrativa:** `201 Created`

```json
{
  "id": 2,
  "name": "GameDex",
  "description": "Aplicación para gestionar una biblioteca de videojuegos",
  "startDate": "2026-12-01",
  "endDate": "2027-06-30",
  "repositoryUrl": "https://github.com/GuillermoRubio02/GameDex",
  "demoUrl": null,
  "picture": null,
  "status": { "id": 1, "name": "En desarrollo" },
  "technologies": [{ "id": 3, "name": "Spring Boot" }],
  "developers": [
    {
      "id": 2,
      "name": "Ana",
      "surname": "Lopez",
      "email": "ana@example.com",
      "linkedinUrl": "https://linkedin.com/in/ejemplo",
      "githubUrl": "https://github.com/ejemplo"
    }
  ]
}
```

Para utilizar el ejemplo se deben haber creado previamente los registros de estado, tecnología y desarrollador, y sustituir los identificadores por los reales.

### 4.4. Ejemplo: actualizar un proyecto

**Petición:** `PUT /api/v1/projects/2`

```json
{
  "name": "GameDex actualizado",
  "description": "Biblioteca digital de videojuegos",
  "startDate": "2026-12-01",
  "endDate": "2027-07-30",
  "repositoryUrl": "https://github.com/GuillermoRubio02/GameDex",
  "demoUrl": null,
  "picture": null,
  "status": { "id": 1 },
  "technologies": [{ "id": 3 }],
  "developers": [{ "id": 2 }, { "id": 3 }]
}
```

**Respuesta:** `200 OK`, con el proyecto actualizado y conservando el ID `2`. El PUT actualiza todos los campos enviados y sustituye las listas de tecnologías y desarrolladores; por ello deben incluirse los datos que se desean conservar.

### 4.5. Ejemplo: añadir un desarrollador y consultar el ranking

**Petición:** `POST /api/v1/projects/2/developers/3` (sin cuerpo JSON).

**Respuesta:** `200 OK`, con el proyecto y sus desarrolladores asociados. Si el desarrollador ya estaba vinculado, no se duplica la asociación.

**Petición:** `GET /api/v1/developers/ranking`

**Respuesta ilustrativa:** `200 OK`

```json
[
  { "id": 2, "name": "Ana", "surname": "Lopez", "totalProjects": 1 },
  { "id": 3, "name": "Carlos", "surname": "Garcia", "totalProjects": 1 }
]
```

El ranking incluye también desarrolladores sin proyectos (`"totalProjects": 0`). Si dos desarrolladores empatan en cantidad, no se garantiza un orden secundario determinado.

### 4.6. Respuestas HTTP y casos especiales

| Código | Significado y uso en la API |
|---|---|
| `200 OK` | Consultas GET, actualización PUT o asociación de desarrolladores correctas. Un GET de lista sin coincidencias devuelve `[]`. |
| `201 Created` | Creación correcta de proyectos, tecnologías o desarrolladores. |
| `204 No Content` | Eliminación correcta, sin cuerpo de respuesta. |
| `400 Bad Request` | Por ejemplo, al crear o actualizar un proyecto sin indicar un estado; también se comprueban IDs nulos de relaciones en la actualización. |
| `404 Not Found` | Proyecto, estado, tecnología o desarrollador referenciado inexistente, según la operación. |
| `409 Conflict` | Se intenta eliminar una tecnología o desarrollador que tiene asociaciones con proyectos; la base de datos impide el borrado. |

Los códigos anteriores describen los casos expresamente implementados. Los errores de validación no gestionados específicamente pueden producir otras respuestas y no se presentan aquí como controlados.

## 5. Estructura del proyecto

```text
apiproyectos/
├── .mvn/
├── database/
│   └── proyectos_schema.sql
├── src/
│   ├── main/
│   │   ├── java/com/example/apiproyectos/
│   │   │   ├── ApiproyectosApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── ProjectController.java
│   │   │   │   ├── DeveloperController.java
│   │   │   │   ├── TechnologyController.java
│   │   │   │   ├── dto/
│   │   │   │   │   ├── ProjectDto.java
│   │   │   │   │   ├── StatusDto.java
│   │   │   │   │   ├── TechnologyDto.java
│   │   │   │   │   ├── DeveloperDto.java
│   │   │   │   │   └── DeveloperRankingDto.java
│   │   │   │   └── converter/
│   │   │   │       ├── ProjectConverter.java
│   │   │   │       ├── StatusConverter.java
│   │   │   │       ├── TechnologyConverter.java
│   │   │   │       └── DeveloperConverter.java
│   │   │   ├── persistance/
│   │   │   │   ├── model/
│   │   │   │   │   ├── Project.java
│   │   │   │   │   ├── Status.java
│   │   │   │   │   ├── Technology.java
│   │   │   │   │   └── Developer.java
│   │   │   │   └── repository/
│   │   │   │       ├── ProjectRepository.java
│   │   │   │       ├── StatusRepository.java
│   │   │   │       ├── TechnologyRepository.java
│   │   │   │       └── DeveloperRepository.java
│   │   │   └── service/
│   │   │       ├── ProjectService.java
│   │   │       ├── StatusService.java
│   │   │       ├── TechnologyService.java
│   │   │       ├── DeveloperService.java
│   │   │       └── impl/
│   │   │           ├── ProjectServiceImpl.java
│   │   │           ├── StatusServiceImpl.java
│   │   │           ├── TechnologyServiceImpl.java
│   │   │           └── DeveloperServiceImpl.java
│   │   └── resources/
│   │       └── application.yaml
│   └── test/java/com/example/apiproyectos/
│       └── ApiproyectosApplicationTests.java
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

Se conserva el nombre del paquete **`persistance`**, tal como se organizó el proyecto originalmente.

### Responsabilidad de cada capa

- **Controller:** define las rutas HTTP, recibe las peticiones y devuelve `ResponseEntity` con el código correspondiente.
- **DTO:** representa los datos de entrada y salida de la API, separándolos de las entidades JPA. `DeveloperRankingDto` incorpora el total calculado de proyectos.
- **Converter:** transforma entre entidades y DTO.
- **Service:** declara las operaciones disponibles.
- **ServiceImpl:** contiene la lógica de negocio, la comprobación de identificadores y la gestión de relaciones.
- **Model:** define las entidades y los mapeos JPA.
- **Repository:** permite consultar y guardar datos mediante Spring Data JPA.

## 6. Decisiones de diseño

1. **Arquitectura por capas:** se separan las peticiones HTTP, la lógica de negocio y el acceso a la base de datos. Se facilita el mantenimiento y las pruebas.
2. **Uso de DTO y Converter:** la API intercambia DTO en lugar de devolver directamente entidades JPA. Los proyectos incluyen un estado y listas de tecnologías y desarrolladores en sus respuestas.
3. **Relaciones gestionadas desde Project:** `@ManyToOne` para Status y `@ManyToMany` con `@JoinTable` para Technology y Developer. Las tablas de unión no necesitan clases de entidad propias.
4. **IDs existentes al crear o modificar proyectos:** el servicio busca primero las entidades referenciadas; si un ID no existe, devuelve `404`. Si no se indica el estado al crear o actualizar un proyecto, devuelve `400`.
5. **PUT como actualización completa:** se conserva el identificador del proyecto, pero se sustituyen los campos y las relaciones por los valores recibidos.
6. **Eliminaciones y seguridad de las relaciones:** borrar un proyecto elimina sus asociaciones en las tablas intermedias, **sin borrar** sus tecnologías, desarrolladores ni estado. En cambio, al intentar eliminar una tecnología o desarrollador que participa en un proyecto, las claves foráneas de MySQL bloquean la operación y la API devuelve **`409 Conflict`**. Los IDs inexistentes producen **`404`**.
7. **Evitar duplicados al asociar desarrolladores:** antes de añadir uno a un proyecto se comprueba si ya está asociado; la tabla intermedia también tiene una clave primaria compuesta.
8. **Ranking:** se obtiene la lista de desarrolladores, se cuenta el número de proyectos de cada uno y se ordena de mayor a menor. También se incluyen quienes tienen cero proyectos.
9. **Transacciones:** las operaciones de creación, actualización, eliminación y asociación de proyectos se realizan con `@Transactional`.
10. **Esquema SQL explícito:** la base de datos se crea con `proyectos_schema.sql`; Hibernate tiene `ddl-auto: none` para evitar cambios automáticos en las tablas.
11. **GitFlow:** se ha trabajado con las ramas `main`, `develop` y ramas `feature`, integradas mediante commits de fusión `--no-ff`.
12. **Alcance del enunciado:** únicamente se exponen los **12 endpoints solicitados**. Status es una entidad de apoyo y no dispone de controlador REST propio.

## 7. Comprobaciones realizadas

Se han probado manualmente mediante Swagger la creación, consulta, actualización y eliminación de proyectos; las consultas por nombre y por estado; la asociación de desarrolladores sin duplicados; el ranking; y las respuestas `404` y `409` en los casos principales.

Se ha ejecutado `mvnw.cmd clean test` con resultado **BUILD SUCCESS** y una prueba de contexto de Spring Boot superada. Esta prueba automática no constituye una batería completa de pruebas de integración de los doce endpoints.

---

**Repositorio:** https://github.com/GuillermoRubio02/ApiProyecto
