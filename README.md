# ESI API — Gestión de Propuestas, Materiales y Jornadas

Aplicación full-stack para administrar categorías, propuestas educativas, materiales y jornadas de Educación Sexual Integral (ESI).

* **Backend:** API REST con **Java 17**, **Spring Boot 3.4**, **Spring Security + JWT**, **Spring Data JPA**, **Flyway** y **MySQL 8**.
* **Frontend:** **React 18**, **Vite** y **Tailwind CSS** (en `frontend/`).

## Stack tecnológico

* **Java 17** & **Spring Boot 3.4** (Web, Security, Data JPA, Validation)
* **JWT (`jjwt`) & BCrypt** (autenticación stateless y roles `USER` / `ADMIN`)
* **MySQL 8** & **Flyway** (migraciones versionadas `V1`–`V5` en `src/main/resources/db/migration`)
* **Springdoc OpenAPI / Swagger UI** (con botón Authorize JWT)
* **React 18, Vite 5 & Tailwind CSS 3**
* **JUnit 5 & Mockito** (tests unitarios de servicios y `@WebMvcTest` de controladores — **38 tests**)
* **Docker & Docker Compose** (API + MySQL 8 containerizados)
* **GitHub Actions** (CI automático con `mvn test` en cada push/PR)

## Arquitectura

```text
src/main/java/com/proyecto/esi/
├── config/       # SecurityConfig (JWT/CORS), JwtAuthenticationFilter, OpenApiConfig, AdminInitializer
├── controller/   # Controladores REST (/api/...)
├── dto/          # Java records para Request/Response y validaciones
├── entity/       # Entidades JPA y enums de dominio
├── exception/    # Excepciones de negocio y GlobalExceptionHandler
├── repository/   # Interfaces Spring Data JPA
└── service/      # Lógica de negocio, JWT y transacciones

frontend/src/
├── api.js        # Cliente HTTP con token JWT automático
├── components/   # AuthForm, PropuestasPanel, MaterialesPanel, JornadasPanel
└── App.jsx       # Navegación principal (Propuestas, Materiales, Jornadas)
```

## Cómo ejecutar el proyecto

### Opción A: Con Docker (recomendado para el backend)
```bash
docker compose up --build
```
*(Compila la API con el `Dockerfile` multi-stage, levanta MySQL 8 con healthcheck y ejecuta las migraciones `V1`–`V5` de Flyway automáticamente, incluyendo datos de prueba iniciales).*

### Opción B: En local (sin Docker)
Requiere MySQL 8 corriendo en tu máquina. Por defecto usa el perfil `dev` (`localhost:3306/bdesi`, usuario `root`). Podés tomar `.env.example` como referencia:
```bash
export DB_URL="jdbc:mysql://localhost:3306/bdesi?useSSL=false&serverTimezone=America/Argentina/Buenos_Aires&allowPublicKeyRetrieval=true"
export DB_USER="root"
export DB_PASS="admin"
export JWT_SECRET="tu_clave_secreta_min_32_bytes"
mvn spring-boot:run
```

### Frontend (React + Vite)
```bash
cd frontend
npm install
npm run dev
```
Disponible en `http://localhost:5173`. En producción se puede configurar `VITE_API_URL` apuntando al backend desplegado.

### Ejecutar los tests
```bash
mvn test
```

## Perfiles y variables de entorno

* `SPRING_PROFILES_ACTIVE`: `dev` (default) o `prod`.
* `DB_URL`, `DB_USER`, `DB_PASS`: conexión a MySQL (obligatorias en `prod`).
* `JWT_SECRET`, `JWT_EXPIRATION_MS`: clave de firma y duración del token JWT (`JWT_SECRET` obligatoria en `prod`).
* `ADMIN_EMAIL`, `ADMIN_PASS`, `ADMIN_NOMBRE`: opcionales para crear automáticamente el usuario `ADMIN` inicial al arrancar (`AdminInitializer`).
* `CORS_ALLOWED_ORIGINS`: orígenes permitidos para el frontend (default `http://localhost:5173`).

## Documentación interactiva (Swagger UI)

Con la aplicación corriendo, acceder a:
* **Swagger UI**: `http://localhost:8080/swagger-ui.html`
* **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## Endpoints principales

| Recurso | Método | Endpoint | Permiso | Descripción |
| :--- | :--- | :--- | :--- | :--- |
| **Health** | `GET` | `/api/health` | Público | Estado de la API |
| **Auth** | `POST` | `/api/auth/register` | Público | Registro de usuario (`USER`) y token JWT |
| **Auth** | `POST` | `/api/auth/login` | Público | Login y obtención de token JWT |
| **Categorías** | `GET` | `/api/categorias` | Público | Listar categorías |
| **Categorías** | `POST` | `/api/categorias` | `ADMIN` | Crear categoría |
| **Propuestas** | `GET` | `/api/propuestas` | Público | Listar con filtro `?estado=` y paginación |
| **Propuestas** | `GET` | `/api/propuestas/aceptadas?categoriaId=` | Público | Listar propuestas aceptadas de una categoría |
| **Propuestas** | `POST` | `/api/propuestas` | `USER` / `ADMIN` | Crear propuesta |
| **Propuestas** | `PUT / DELETE` | `/api/propuestas/{id}` | `ADMIN` | Editar o eliminar propuesta |
| **Propuestas** | `PATCH` | `/api/propuestas/{id}/estado` | `ADMIN` | Aprobar o rechazar (motivo obligatorio al rechazar) |
| **Materiales** | `GET` | `/api/materiales` | Público | Listar con filtro `?categoriaId=` y paginación |
| **Materiales** | `GET` | `/api/materiales/de-propuestas` | Público | Listar materiales originados desde propuestas |
| **Materiales** | `POST / PUT / DELETE` | `/api/materiales` | `ADMIN` | Crear, editar o eliminar material |
| **Materiales** | `POST` | `/api/materiales/{id}/propuestas/{propId}` | `ADMIN` | Asignar propuesta aceptada (marca prioritario si > 3) |
| **Jornadas** | `GET` | `/api/jornadas` | Público | Listar con filtro `?categoriaId=` y paginación |
| **Jornadas** | `POST / PUT / DELETE` | `/api/jornadas` | `ADMIN` | Crear, editar o eliminar jornada |
| **Jornadas** | `POST` | `/api/jornadas/{id}/materiales/{matId}` | `ADMIN` | Asignar material de la misma categoría |
