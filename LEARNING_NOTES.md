# `post-api_proj` — Project Overview & Learning Notes

## 1. What Is This Project?

`post-api_proj` is a **pure backend REST API** built with **Java 21** and **Spring Boot 4.2.0** (Maven) that lets clients create and retrieve posts stored permanently in a **PostgreSQL** database.

There is no frontend UI (no HTML/CSS/React). Clients like **Postman** or a web browser send HTTP requests to `localhost:8080`, and the backend responds with **JSON**.

### Tech Stack
- **Language & Build:** Java 21, Maven (`pom.xml`)
- **Web Server & API:** Spring Boot Web (`spring-boot-starter-web`) with embedded **Tomcat** on port `8080`
- **Database & ORM:** PostgreSQL (running in Docker) + Spring Data JPA / Hibernate (`spring-boot-starter-data-jpa`)
- **Validation:** Bean Validation (`spring-boot-starter-validation`)
- **Migrations:** Flyway (`spring-boot-starter-flyway` + `flyway-database-postgresql`)
- **Code Generation:** Lombok (`org.projectlombok:lombok`)
- **Containerization:** Docker & Docker Compose

### Project File Map
- `src/main/java/com/example/post_api_proj/PostApiProjApplication.java` — Main entry point (`@SpringBootApplication`) that starts Tomcat and wires the app.
- `src/main/java/com/example/post_api_proj/PostController.java` — HTTP layer (`@RestController`) handling `GET`, `POST`, `PUT`, and `DELETE` endpoints for `/posts`.
- `src/main/java/com/example/post_api_proj/CreatePostRequest.java` — Input DTO (`record`) with validation rules for creating a post (`title`, `content`).
- `src/main/java/com/example/post_api_proj/UpdatePostRequest.java` — Input DTO (`record`) with validation rules for updating a post (`title`, `content`).
- `src/main/java/com/example/post_api_proj/GlobalExceptionHandler.java` — Global error handler (`@RestControllerAdvice`) returning clean JSON for validation (`400`) and not-found (`404`) errors.
- `src/main/java/com/example/post_api_proj/PostService.java` — Business logic layer (`@Service`) between the controller and repository.
- `src/main/java/com/example/post_api_proj/PostRepository.java` — Database interface extending `JpaRepository<Post, Integer>`.
- `src/main/java/com/example/post_api_proj/Post.java` — JPA `@Entity` mapped to the `posts` table in PostgreSQL.
- `src/main/resources/db/migration/V1__create_posts_table.sql` — Official SQL migration blueprint for creating the `posts` table.
- `src/main/resources/db/migration/V2__create_author_table.sql` — Second SQL migration creating the `author` table.
- `src/main/resources/application.properties` — Database connection settings (`localhost:5432/post_api_db`), Hibernate config (`ddl-auto=validate`, `show-sql=true`), and Flyway config (`baseline-on-migrate=true`).
- `.dockerignore` — Tells Docker to skip `.git/` and `target/` during builds.
- `Dockerfile` — 2-stage build recipe that compiles the Spring Boot `.jar` and runs it on Java 21.
- `docker-compose.yml` — Runs `db` (PostgreSQL 18 + volume) and `api` (Spring Boot) together on one Docker network.
- `postman/collections/POST API (Spring Boot)/` — Saved Postman Collection requests (`GET`, `POST`, `PUT`, `DELETE`).

---

## 2. What You Learned (Phases 1–6)

### Phase 1 — Spring Boot & Embedded Tomcat
- **`@SpringBootApplication`** scans your package, wires classes together automatically, and launches the embedded **Tomcat** web server on `localhost:8080`.
- **Tomcat** is the "front door / mail slot" of your backend—it listens on port `8080` for HTTP requests from Postman or your browser and sends HTTP responses back.
- **`pom.xml`** manages all project dependencies.

### Phase 2 — Layered Architecture & Web MVC
Your API is split into clean layers so each class has one job:
1. **Controller (`@RestController`)**: Receives HTTP requests (`@GetMapping("/posts")`, `@PostMapping("/posts")`), reads JSON via `@RequestBody`, and sets HTTP status codes like `@ResponseStatus(HttpStatus.CREATED)` (`201`).
2. **DTO (`CreatePostRequest`)**: Defines the exact JSON input the client is allowed to send, keeping internal fields like `id` separate.
3. **Service (`@Service`)**: Contains business logic, converts DTOs into `Post` entities, and handles errors (e.g., `404 NOT_FOUND`).
- **Constructor Injection**: Passing `PostService` into `PostController` and `PostRepository` into `PostService` lets Spring supply those objects automatically.

### Phase 3 — PostgreSQL, Docker & Spring Data JPA
- **`@Entity` & `@Table(name="posts")`**: Maps the `Post` Java class to the `posts` table in PostgreSQL.
- **`@Id` & `@GeneratedValue(strategy = GenerationType.IDENTITY)`**: Lets PostgreSQL auto-generate `id` (`1, 2, 3...`) on insert.
- **`JpaRepository<Post, Integer>`**: Gives you `.findAll()`, `.findById(id)`, `.save(post)`, and `.deleteById(id)` without writing SQL by hand.
- **`spring.jpa.hibernate.ddl-auto=update`**: Automatically creates/updates database tables to match `@Entity` classes.
- **`spring.jpa.show-sql=true`**: Prints the generated SQL (`Hibernate: insert into posts ...`, `Hibernate: select ...`) in the terminal.

### Phase 4 — Full CRUD, Validation & Error Handling
- **DTO (Data Transfer Object)**: A simple `record` (`CreatePostRequest`, `UpdatePostRequest`) that controls what JSON the client is allowed to send (for example, keeping `id` out of the request body so PostgreSQL generates it).
- **`@Valid`**: Placed before `@RequestBody` in `PostController` so Spring runs `@NotBlank` and `@Size` checks *before* entering the method.
  - Invalid field values (like `""` or `"   "`) throw `MethodArgumentNotValidException` (`400 Bad Request`) and never touch PostgreSQL.
  - Broken JSON syntax (like missing quotes) fails earlier during JSON parsing with `HttpMessageNotReadableException`.
- **`@PathVariable`**: Grabs `{id}` from the URL (e.g., `/posts/4` → `int id = 4`).
- **Full CRUD Endpoints & SQL Flow:**
  - **Create (`POST /posts`)** → `postRepository.save(newPost)` → `INSERT` → **`201 Created`**
  - **Read All (`GET /posts`)** → `postRepository.findAll()` → `SELECT` → **`200 OK`**
  - **Read One (`GET /posts/{id}`)** → `postRepository.findById(id)` → `SELECT ... WHERE id=?` → **`200 OK`** (or **`404 Not Found`**)
  - **Update (`PUT /posts/{id}`)** → `getPostById(id)` + `.setTitle/.setContent` + `save(...)` → `SELECT` then `UPDATE` → **`200 OK`** (or **`404 Not Found`**)
  - **Delete (`DELETE /posts/{id}`)** → `getPostById(id)` + `delete(...)` → `SELECT` then `DELETE` → **`204 No Content`** (or **`404 Not Found`**)
- **Global Error Handling (`@RestControllerAdvice` + `@ExceptionHandler`)**:
  - Catches `MethodArgumentNotValidException` (`400`) and `ResponseStatusException` (`404`) across all controllers so errors return clean, consistent JSON instead of Spring's default error payload.
  - Built-in Java features used: `for` loops / lambdas (`err -> ...`) and `LinkedHashMap` to preserve JSON key order.

### Phase 5 — Flyway Database Migrations
- **What Flyway does:** Acts like version control (Git) for your database tables using numbered SQL scripts (`V1__...sql`, `V2__...sql`) in `src/main/resources/db/migration/`.
- **Why double underscore (`__`) matters:** Flyway requires `V<version>__<description>.sql` (e.g., `V1__create_posts_table.sql`).
- **`GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY`:** PostgreSQL's auto-increment primary key syntax (matches `@GeneratedValue(strategy = GenerationType.IDENTITY)` in `Post.java`).
- **`flyway_schema_history`:** Flyway's tracking table in PostgreSQL that records which migrations have already run (`version`, `description`, `success`) so they never run twice.
- **`spring.flyway.baseline-on-migrate=true`:** Marks `V1` as already applied on an existing database (`posts` already had data from Phase 3) without wiping rows.
- **`spring.jpa.hibernate.ddl-auto=validate`:** Tells Hibernate to stop modifying tables and only verify that `Post.java` matches PostgreSQL.
- **Core Flyway concepts/commands:** `migrate` (runs pending scripts automatically on startup), `info`, `validate` (checksum check), `baseline`, `repair`.
- **Tested `V2` migration (`V2__create_author_table.sql`):** Placed inside `src/main/resources/db/migration/`, restarted the app, and verified `author` appeared in `\dt` with version `2` (`create author table`) recorded in `flyway_schema_history`.

### Phase 6 — Docker & Docker Compose
- **Docker vs. Git:** Git shares your source code; Docker shares the running environment (Java 21 + PostgreSQL 18) pulled from Docker Hub so anyone with Docker can run the app with one command.
- **`Dockerfile` (2-stage build):**
  - Stage 1 (`eclipse-temurin:21-jdk`): Compiles your code into a `.jar` using `./mvnw package -DskipTests`.
  - Stage 2 (`eclipse-temurin:21-jre`): Copies only the `.jar` into a smaller runtime image and runs `java -jar app.jar` on port `8080`.
- **`docker-compose.yml`:**
  - Starts `db` (`postgres:18` with a persistent `postgres_data` volume at `/var/lib/postgresql`) and `api` (your Spring Boot container) on the same private Docker network.
  - **`SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/post_api_db`:** Overrides `localhost:5432` from `application.properties` so `api` talks to `db` by service name.
  - **`healthcheck` + `depends_on`:** Makes `api` wait until PostgreSQL is ready (`pg_isready`).
  - **`"8080:8080"` (`PC_PORT:CONTAINER_PORT`):** Forwards requests from your PC/network port `8080` into the `api` container.
  - On first boot of the fresh `postgres_data` volume, Flyway (`V1`, `V2`) automatically creates the tables.

### Bonus — Lombok & Phase 7 (Postman Collection)
- **Lombok (`@Getter`, `@Setter`, `@NoArgsConstructor`, `@RequiredArgsConstructor`):** Automatically generates getters, setters, the empty JPA constructor in `Post.java`, and `private final` constructors at compile time so there's less boilerplate Java.
- **Postman Collection (`postman/collections/POST API (Spring Boot)/`):** Saved all 5 CRUD requests (`GET`, `POST`, `PUT`, `DELETE`) using `{{baseUrl}}` and committed them to Git so teammates can test the API immediately.

---

## 3. How a `POST /posts` Request Works

1. **Postman** sends `POST http://localhost:8080/posts` with a JSON body (`title`, `content`).
2. **Tomcat** receives the request on port `8080` and routes it to **`PostController`**, which converts the JSON into a **`CreatePostRequest`**.
3. **`PostController`** calls **`PostService.createPost(...)`**, which creates a new **`Post`** object.
4. **`PostService`** calls **`PostRepository.save(...)`**, and Hibernate generates an `INSERT INTO posts ...` SQL statement.
5. **PostgreSQL** saves the row to disk and auto-generates the `id`.
6. The saved **`Post`** (now with its new `id`) travels back through `PostRepository` → `PostService` → `PostController` → **Postman** as JSON with status **`201 Created`**.

---

## 4. Running, Testing & Docker Cheat Sheet

### Start the App
```powershell
.\mvnw.cmd spring-boot:run
```

### Verify Endpoints
- **Postman:**
  - `GET http://localhost:8080/posts` → `200 OK`
  - `POST http://localhost:8080/posts` (Body → raw → JSON) → `201 Created` with auto-generated `id`
- **Browser:** Open `http://localhost:8080/posts` and check DevTools → Network tab (`200`).
- **Terminal logs:** Watch for `Hibernate: insert into posts ...` and `Hibernate: select ... from posts`.

### Common Docker Commands (`post-api-db`)
```powershell
# Check running containers
docker ps

# Start / stop PostgreSQL container
docker start post-api-db
docker stop post-api-db

# Inspect rows directly in PostgreSQL
docker exec -it post-api-db psql -U postgres -d post_api_db -c "SELECT * FROM posts;"

# List all tables / inspect columns / check Flyway history
docker exec -it post-api-db psql -U postgres -d post_api_db -c "\dt"
docker exec -it post-api-db psql -U postgres -d post_api_db -c "\d posts"
docker exec -it post-api-db psql -U postgres -d post_api_db -c "SELECT version, description, success FROM flyway_schema_history;"

# View container logs
docker logs post-api-db

# Docker Compose commands (stop standalone post-api-db first)
docker compose up --build      # Build & start db + api
docker compose up -d --build   # Same, in background
docker compose ps              # Check Compose containers
docker compose logs -f api     # Watch live Spring Boot logs
docker compose down            # Stop Compose containers (keeps postgres_data volume)
```

---

## 5. Exposing to Local Network (LAN) & Connecting Next.js

### 1. Spring Boot Network Settings (`application.properties`)
```properties
server.address=0.0.0.0
server.port=8080
```
- `0.0.0.0` lets Tomcat accept requests from other devices on your local network (not just `localhost`).

### 2. CORS for Browser / Next.js Frontends (`PostController.java`)
- Browsers block `fetch()` calls from another port or IP unless the backend allows it via `@CrossOrigin`:
  ```java
  @CrossOrigin(origins = "*") // for local dev; use specific frontend URL in production
  ```

### 3. Windows Firewall & Network Checklist
- **Network Profile:** Set your active Wi-Fi or Ethernet network to **Private** (not Public).
- **Firewall Rule:** In **Windows Defender Firewall with Advanced Security → Inbound Rules → New Rule**, allow **TCP port `8080`** on the **Private** profile only.
- **VPNs (e.g., Cloudflare WARP):** Pause/disconnect while testing LAN connections if devices time out.
- **Find your IP:** Run `ipconfig` and use the `IPv4 Address` under your active Wi-Fi/Ethernet adapter (e.g., `http://192.168.20.198:8080/posts`).
- **Verify port `8080` is open / closed:**
  ```powershell
  netstat -ano | findstr :8080
  ```
  *(Stopping the app with `Ctrl + C` closes port `8080` immediately.)*

### 4. Next.js Frontend (`.env.local`)
- Store the backend URL in the Next.js project's `.env.local` (must start with `NEXT_PUBLIC_` for client-side `fetch`), and restart `npm run dev` after editing it:
  ```env
  NEXT_PUBLIC_API_URL=http://192.168.20.198:8080/posts
  ```

---

## 6. Roadmap Status
- **Phase 1 — Spring Boot & Embedded Tomcat:** Completed
- **Phase 2 — Layered Architecture & Web MVC (`GET` / `POST`):** Completed
- **Phase 3 — PostgreSQL, Docker & Spring Data JPA:** Completed
- **Phase 4 — Full CRUD, Validation (`@Valid`) & Clean Error Handling (`@RestControllerAdvice`):** Completed
- **Phase 5 — Flyway Database Migrations:** Completed
- **Phase 6 — Docker & Docker Compose:** Completed
- **Bonus — Lombok:** Completed
- **Phase 7 — API Documentation & Testing Hand-off:** Postman Collection Completed (Swagger UI skipped for now)
