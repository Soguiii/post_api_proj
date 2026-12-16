# Practice Mini-Projects & Future API Ideas

A step-by-step practice guide to strengthen your **plain Java** fundamentals first, then build muscle memory with **Spring Boot** before connecting your API to **Next.js**.

---

## 1. Plain Java Mini-Projects (No Spring Boot, No Docker)

Do these in a simple Java console app (`main()` + `Scanner`) so `class`, `record`, `List`, `Map`, and methods feel second nature.

### Mini-Project A: Console To-Do / Note Manager
- **Goal:** Add, view, and delete notes in the terminal.
- **Java concepts practiced:**
  - `class Note` (fields, constructor, getters/setters — just like `Post.java`)
  - `ArrayList<Note>` (storing multiple items in memory)
  - `for` loops & `if` statements (printing and finding items)

### Mini-Project B: Console Contact Book
- **Goal:** Store contacts by an auto-incrementing ID (`1, 2, 3...`), look up a contact by ID, update it, or print `"Contact not found"`.
- **Java concepts practiced:**
  - `HashMap<Integer, Contact>` (key-value lookup — mirrors `Map` and `findById`)
  - Throwing or handling a "not found" case cleanly
  - Separating `void` methods (update/delete) from methods that return a value (`getContact`)

### Mini-Project C: Simple Expense Tracker
- **Goal:** Log expenses (`title`, `amount`) and print the total spent.
- **Java concepts practiced:**
  - `record Expense(String title, double amount)` (read-only DTO practice)
  - Looping through a `List<Expense>` to calculate a total

---

## 2. Beginner Spring Boot API Projects (Practice Before Next.js)

Build **one** of these from scratch using your [LEARNING_NOTES.md](LEARNING_NOTES.md) as a reference (same `Controller → Service → Repository → PostgreSQL` pattern as `post-api_proj`).

### API Project 1: To-Do List API *(Best First Practice)*
- **Fields:** `id`, `title` (`@NotBlank`), `completed` (`boolean`)
- **Endpoints:**
  - `GET /todos` — list all todos
  - `GET /todos/{id}` — get one todo (`404` if missing)
  - `POST /todos` — create a new todo (`201`)
  - `PUT /todos/{id}` — edit title or toggle `completed` (`true` / `false`)
  - `DELETE /todos/{id}` — delete a todo (`204`)

### API Project 2: Book / Reading Tracker API
- **Fields:** `id`, `title`, `author`, `finished` (`boolean`)
- **Why it's good:** Same CRUD structure, plus great practice writing Flyway `V1__create_books_table.sql`.

### API Project 3: Notes API with Keyword Search
- **Extra feature:** Add `GET /notes?search=java` using a Spring Data JPA derived query (`findByTitleContainingIgnoreCase(String keyword)`).

---

## 3. Checklist for Your Assigned Next.js + Spring Boot Project

When you are ready to build the backend for your **Next.js** frontend:

1. **Design the resource & table first** (write `V1__create_<table>.sql` for Flyway + matching `@Entity`).
2. **Build the 3 layers** (`Controller` → `Service` → `Repository`) + DTOs (`Create...Request`, `Update...Request`).
3. **Add `@Valid` + `GlobalExceptionHandler`** so Next.js gets clean `400` and `404` JSON errors it can display in the UI.
4. **Test every endpoint in Postman first** before touching Next.js.
5. **Enable CORS on your Spring Boot Controller** so Next.js (`http://localhost:3000`) is allowed to call Spring Boot (`http://localhost:8080`):
   ```java
   @CrossOrigin(origins = "http://localhost:3000")
   @RestController
   public class YourController { ... }
   ```
6. **Connect Next.js** using `fetch("http://localhost:8080/...")`.

---

## 4. Future Feature Plan for `post-api_proj`: Attach Images to Posts

**Recommended approach:** Save the image file in a local `uploads/` folder and store only the file path (`image_url`) in PostgreSQL (instead of storing raw image bytes in the database).

### Implementation Plan
1. **Database (Flyway `V3`):** Add `image_url VARCHAR(255)` to `posts` via `V3__add_image_url_to_posts.sql`, and add `private String imageUrl;` to `Post.java`.
2. **File Upload (`MultipartFile`):** Accept `FormData` (`multipart/form-data`) from Next.js, save the file to an `uploads/` folder with a unique filename (e.g., `UUID`), and store `/uploads/<filename>` in PostgreSQL.
3. **Serve Static Images:** Configure Spring Boot (`WebMvcConfigurer`) to serve `/uploads/**` from the local `uploads/` folder.
4. **Next.js Frontend:** Send the image via `FormData` and display it using `<img src={`${API_BASE}${post.imageUrl}`} />`.
