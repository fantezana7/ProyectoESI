# ESI API — Gestión de Materiales, Propuestas y Jornadas

API REST desarrollada con **Java 17**, **Spring Boot 3**, **Spring Data JPA**, **Flyway** y **MySQL** para administrar categorías, propuestas educativas, materiales y jornadas de Educación Sexual Integral (ESI).

## Stack tecnológico

* **Java 17** & **Spring Boot 3.4** (Web, Data JPA, Validation)
* **MySQL 8** & **Flyway** (migraciones versionadas en `src/main/resources/db/migration`)
* **Springdoc OpenAPI / Swagger UI**
* **JUnit 5 & Mockito** (tests unitarios de servicios y `@WebMvcTest` de controladores — 34 tests)
* **Docker & Docker Compose** (API + MySQL 8 containerizados)
* **GitHub Actions** (CI automático con `mvn test` en cada push/PR)

## Arquitectura

```text
src/main/java/com/proyecto/esi/
├── config/       # Configuración OpenAPI / Swagger
├── controller/   # Controladores REST (/api/...)
├── dto/          # Java records para Request/Response y validaciones
├── entity/       # Entidades JPA y enums de dominio
├── exception/    # Excepciones de negocio y GlobalExceptionHandler
├── repository/   # Interfaces Spring Data JPA
└── service/      # Lógica de negocio y transacciones
```

## Cómo ejecutar el proyecto

### 1. Levantar todo el entorno con Docker (API + MySQL)
```bash
docker compose up --build
```
*(Esto compila la API con el `Dockerfile` multi-stage, levanta MySQL 8 con healthcheck y ejecuta las migraciones de Flyway automáticamente).*

### 2. Configurar variables de entorno (opcional)
Por defecto usa `localhost:3306/bdesi`, usuario `root` y contraseña vacía (o `DB_PASS`). Podés tomar `.env.example` como referencia:
```bash
export DB_URL="jdbc:mysql://localhost:3306/bdesi?useSSL=false&serverTimezone=America/Argentina/Buenos_Aires&allowPublicKeyRetrieval=true"
export DB_USER="root"
export DB_PASS="admin"
```

### 3. Ejecutar la aplicación y los tests
```bash
mvn test
mvn spring-boot:run
```

## Documentación interactiva (Swagger UI)

Con la aplicación corriendo, acceder a:
* **Swagger UI**: `http://localhost:8080/swagger-ui.html`
* **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## Endpoints principales

| Recurso | Método | Endpoint | Descripción |
| :--- | :--- | :--- | :--- |
| **Health** | `GET` | `/api/health` | Estado de la API |
| **Categorías** | `GET / POST` | `/api/categorias` | Listar o crear categorías |
| **Propuestas** | `GET / POST / PUT / DELETE` | `/api/propuestas` | CRUD, filtro `?estado=` y paginación (`?page=&size=&sort=`) |
| **Propuestas** | `PATCH` | `/api/propuestas/{id}/estado` | Aprobar o rechazar (requiere motivo) |
| **Materiales** | `GET / POST / PUT / DELETE` | `/api/materiales` | CRUD, filtro `?categoriaId=` y paginación (`?page=&size=&sort=`) |
| **Materiales** | `GET` | `/api/materiales/de-propuestas` | Listar materiales con propuestas asignadas |
| **Materiales** | `POST` | `/api/materiales/{id}/propuestas/{propId}` | Asignar propuesta aceptada (marca prioritario si > 3) |
| **Jornadas** | `GET / POST / PUT / DELETE` | `/api/jornadas` | CRUD, filtro `?categoriaId=` y paginación (`?page=&size=&sort=`) |
| **Jornadas** | `POST` | `/api/jornadas/{id}/materiales/{matId}` | Asignar material de la misma categoría |
